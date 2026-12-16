package com.labtrack.service;

import com.labtrack.dao.*;
import com.labtrack.model.*;
import com.labtrack.util.*;
import lombok.Value;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class AdminService {
    @Value public static class SpecRow {
        SpecLimit spec; String testName;
        public String getRange() { return SpecEvaluator.range(spec.getMinValue(), spec.getMaxValue()); }
        public String getMinText() { return SpecEvaluator.plain(spec.getMinValue()); }
        public String getMaxText() { return SpecEvaluator.plain(spec.getMaxValue()); }
    }

    private final TestDefinitionDAO testDao;
    private final SpecLimitDAO specDao;

    public AdminService() { this(new TestDefinitionDAO(), new SpecLimitDAO()); }
    public AdminService(TestDefinitionDAO t, SpecLimitDAO s) { this.testDao = t; this.specDao = s; }

    private static void requireAdmin(User u) {
        if (u.getRole() != Role.ADMIN) throw new AppException.Forbidden("Administrators only");
    }

    public List<TestDefinition> tests(User u) {
        requireAdmin(u);
        return Tx.call(c -> testDao.findAll(c));
    }

    public Optional<TestDefinition> test(User u, long id) {
        requireAdmin(u);
        return Tx.call(c -> testDao.findById(c, id));
    }

    public void saveTest(User u, Long id, String name, String unit, String method) {
        requireAdmin(u);
        String n = req(name, "Test name", 100);
        String un = req(unit, "Unit", 20);
        String m = method == null || method.isBlank() ? null : method.trim();
        if (m != null && m.length() > 100) throw new AppException.Validation("Method must be at most 100 characters");
        Tx.call(c -> {
            TestDefinition t = new TestDefinition();
            t.setName(n); t.setUnit(un); t.setMethod(m);
            try {
                if (id == null) {
                    testDao.insert(c, t);
                } else {
                    testDao.findById(c, id).orElseThrow(() -> new AppException.NotFound("Test not found"));
                    t.setId(id);
                    testDao.update(c, t);
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new AppException.Validation("A test named \"" + n + "\" already exists");
            }
            return null;
        });
    }

    public List<SpecRow> specs(User u) {
        requireAdmin(u);
        return Tx.call(c -> {
            Map<Long, String> names = new HashMap<>();
            for (TestDefinition t : testDao.findAll(c)) names.put(t.getId(), t.getName());
            List<SpecRow> rows = new ArrayList<>();
            for (SpecLimit sp : specDao.findAll(c)) rows.add(new SpecRow(sp, names.get(sp.getTestDefId())));
            return rows;
        });
    }

    public Optional<SpecRow> spec(User u, long testDefId, String material) {
        requireAdmin(u);
        return Tx.call(c -> {
            Optional<SpecLimit> sp = specDao.find(c, testDefId, material);
            if (sp.isEmpty()) return Optional.<SpecRow>empty();
            String name = testDao.findById(c, testDefId).map(TestDefinition::getName).orElse("");
            return Optional.of(new SpecRow(sp.get(), name));
        });
    }

    public void saveSpec(User u, long testDefId, String material, String minRaw, String maxRaw) {
        requireAdmin(u);
        String m = req(material, "Material", 100);
        BigDecimal min = limit(minRaw, "Minimum");
        BigDecimal max = limit(maxRaw, "Maximum");
        if (min == null && max == null) throw new AppException.Validation("Enter a minimum, a maximum, or both");
        if (min != null && max != null && min.compareTo(max) > 0)
            throw new AppException.Validation("Minimum cannot be greater than maximum");
        Tx.call(c -> {
            testDao.findById(c, testDefId).orElseThrow(() -> new AppException.NotFound("Test not found"));
            SpecLimit sp = new SpecLimit();
            sp.setTestDefId(testDefId); sp.setMaterial(m); sp.setMinValue(min); sp.setMaxValue(max);
            specDao.find(c, testDefId, m).ifPresent(old -> sp.setRuleScript(old.getRuleScript()));
            specDao.upsert(c, sp);
            return null;
        });
    }

    private static BigDecimal limit(String raw, String label) {
        return raw == null || raw.isBlank() ? null : ResultService.parse(raw.trim(), label);
    }
    private static String req(String v, String label, int max) {
        if (v == null || v.isBlank()) throw new AppException.Validation(label + " is required");
        String t = v.trim();
        if (t.length() > max) throw new AppException.Validation(label + " must be at most " + max + " characters");
        return t;
    }
}
