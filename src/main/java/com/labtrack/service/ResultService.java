package com.labtrack.service;

import com.labtrack.dao.*;
import com.labtrack.model.*;
import com.labtrack.util.*;
import lombok.Value;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class ResultService {
    private static final BigDecimal MAX_ABS = new BigDecimal("99999999");

    @Value public static class Row {
        TestDefinition test; SpecLimit spec; TestResult result;
        public String getRange() { return SpecEvaluator.range(spec.getMinValue(), spec.getMaxValue()); }
        public String getValueText() { return result == null ? "" : SpecEvaluator.plain(result.getResultValue()); }
    }
    @Value public static class Form { Sample sample; List<Row> rows; }

    private final SampleDAO sampleDao;
    private final TestDefinitionDAO testDao;
    private final SpecLimitDAO specDao;
    private final TestResultDAO resultDao;

    public ResultService() { this(new SampleDAO(), new TestDefinitionDAO(), new SpecLimitDAO(), new TestResultDAO()); }
    public ResultService(SampleDAO s, TestDefinitionDAO t, SpecLimitDAO sp, TestResultDAO r) {
        this.sampleDao = s; this.testDao = t; this.specDao = sp; this.resultDao = r;
    }

    public static boolean canEnter(User u) { return u.getRole() == Role.ANALYST || u.getRole() == Role.ADMIN; }

    public Form form(User u, long sampleId) {
        requireEnter(u);
        return Tx.call(c -> {
            Sample s = load(c, sampleId);
            requireTesting(s);
            List<SpecLimit> specs = requireSpecs(c, s);
            Map<Long, TestResult> existing = new HashMap<>();
            for (TestResult r : resultDao.findBySample(c, sampleId)) existing.put(r.getTestDefId(), r);
            List<Row> rows = new ArrayList<>();
            for (SpecLimit sp : specs) {
                TestDefinition t = testDao.findById(c, sp.getTestDefId())
                    .orElseThrow(() -> new AppException.NotFound("Test not found"));
                rows.add(new Row(t, sp, existing.get(sp.getTestDefId())));
            }
            rows.sort(Comparator.comparing(r -> r.getTest().getName()));
            return new Form(s, rows);
        });
    }

    /** Validates every entered value first; nothing is saved if any value is bad. */
    public void save(User u, long sampleId, Map<Long, String> raw) {
        requireEnter(u);
        Tx.call(c -> {
            Sample s = load(c, sampleId);
            requireTesting(s);
            List<TestResult> out = new ArrayList<>();
            for (SpecLimit sp : requireSpecs(c, s)) {
                String text = raw.get(sp.getTestDefId());
                if (text == null || text.isBlank()) continue;
                TestDefinition t = testDao.findById(c, sp.getTestDefId())
                    .orElseThrow(() -> new AppException.NotFound("Test not found"));
                BigDecimal v = parse(text.trim(), t.getName());
                TestResult r = new TestResult();
                r.setSampleId(sampleId); r.setTestDefId(t.getId()); r.setResultValue(v);
                r.setOutcome(SpecEvaluator.evaluate(v, sp.getMinValue(), sp.getMaxValue()));
                r.setEnteredBy(u.getId());
                out.add(r);
            }
            if (out.isEmpty()) throw new AppException.Validation("Enter at least one result");
            for (TestResult r : out) resultDao.upsert(c, r);
            return null;
        });
    }

    static BigDecimal parse(String text, String label) {
        if (text.length() > 40) throw new AppException.Validation(label + ": value is too long");
        BigDecimal v;
        try { v = new BigDecimal(text); }
        catch (NumberFormatException e) { throw new AppException.Validation(label + ": \"" + text + "\" is not a number"); }
        if (v.abs().compareTo(MAX_ABS) > 0) throw new AppException.Validation(label + ": value is too large");
        if (v.stripTrailingZeros().scale() > 4) throw new AppException.Validation(label + ": at most 4 decimal places allowed");
        return v;
    }

    private Sample load(Connection c, long id) throws SQLException {
        return sampleDao.findById(c, id).orElseThrow(() -> new AppException.NotFound("Sample not found"));
    }
    private List<SpecLimit> requireSpecs(Connection c, Sample s) throws SQLException {
        List<SpecLimit> l = specDao.findByMaterial(c, s.getMaterial());
        if (l.isEmpty()) throw new AppException.Validation(
            "No specifications are defined for " + s.getMaterial() + ". Ask an administrator to add them.");
        return l;
    }
    private static void requireTesting(Sample s) {
        if (s.getStatus() != SampleStatus.IN_TESTING)
            throw new AppException.Validation("Results can only be entered while the sample is IN_TESTING (current: " + s.getStatus() + ")");
    }
    private static void requireEnter(User u) {
        if (!canEnter(u)) throw new AppException.Forbidden("Only analysts can enter results");
    }
}
