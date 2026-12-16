package com.labtrack.service;

import com.labtrack.dao.*;
import com.labtrack.model.*;
import com.labtrack.util.*;
import lombok.Value;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public class SampleService {
    static final int PAGE_SIZE = 10;

    @Value public static class Page { List<Sample> items; long total; int page; int pages; }
    @Value public static class Detail { Sample sample; List<StatusChange> history; List<TestResult> results; int required; long oos; }

    private final SampleDAO sampleDao;
    private final StatusHistoryDAO historyDao;
    private final TestResultDAO resultDao;
    private final SpecLimitDAO specDao;
    private final AuditService audit = new AuditService();

    public SampleService() { this(new SampleDAO(), new StatusHistoryDAO(), new TestResultDAO(), new SpecLimitDAO()); }
    public SampleService(SampleDAO s, StatusHistoryDAO h, TestResultDAO r, SpecLimitDAO sp) {
        this.sampleDao = s; this.historyDao = h; this.resultDao = r; this.specDao = sp;
    }

    public static boolean canRegister(User u) { return u.getRole() == Role.ANALYST || u.getRole() == Role.ADMIN; }

    public Page list(String q, SampleStatus st, int page) {
        return Tx.call(c -> {
            String query = q == null ? "" : q.trim();
            long total = sampleDao.count(c, query, st);
            int pages = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            int pg = Math.min(Math.max(page, 1), pages);
            return new Page(sampleDao.search(c, query, st, (pg - 1) * PAGE_SIZE, PAGE_SIZE), total, pg, pages);
        });
    }

    public Detail detail(long id) {
        return Tx.call(c -> {
            Sample s = sampleDao.findById(c, id).orElseThrow(() -> new AppException.NotFound("Sample not found"));
            List<TestResult> rs = resultDao.findBySample(c, id);
            long oos = rs.stream().filter(r -> r.getOutcome() == ResultOutcome.FAIL).count();
            return new Detail(s, historyDao.findBySample(c, id), rs, specDao.findByMaterial(c, s.getMaterial()).size(), oos);
        });
    }

    public List<String> materials() {
        return Tx.call(c -> specDao.findAll(c).stream().map(SpecLimit::getMaterial).distinct().toList());
    }

    public Sample create(User u, String material, String batch, String receivedRaw) {
        if (!canRegister(u)) throw new AppException.Forbidden("Only analysts can register samples");
        String m = req(material, "Material", 100);
        String b = req(batch, "Batch number", 50);
        LocalDateTime at = parseDate(receivedRaw);
        return Tx.call(c -> {
            int year = LocalDate.now().getYear();
            long seq = sampleDao.countByYear(c, year) + 1;
            for (int i = 0; i < 5; i++) {
                Sample s = new Sample();
                s.setSampleCode(String.format("LT-%d-%04d", year, seq + i));
                s.setMaterial(m); s.setBatchNo(b); s.setReceivedAt(at);
                s.setStatus(SampleStatus.RECEIVED); s.setCreatedBy(u.getId());
                try {
                    s.setId(sampleDao.insert(c, s));
                } catch (SQLIntegrityConstraintViolationException dup) {
                    continue;
                }
                historyDao.insert(c, s.getId(), null, SampleStatus.RECEIVED, u.getId(), "Sample registered");
                audit.log(c, u, "SAMPLE", s.getId(), "created", null, s.getSampleCode(), null);
                return s;
            }
            throw new IllegalStateException("Could not allocate a sample code");
        });
    }

    public void update(User u, long id, String material, String batch, String receivedRaw, String reasonRaw) {
        if (!canRegister(u)) throw new AppException.Forbidden("Only analysts can edit samples");
        String m = req(material, "Material", 100);
        String b = req(batch, "Batch number", 50);
        LocalDateTime at = parseDate(receivedRaw);
        String why = AuditService.reason(reasonRaw, true);
        Tx.call(c -> {
            Sample s = sampleDao.findById(c, id).orElseThrow(() -> new AppException.NotFound("Sample not found"));
            if (s.getStatus() != SampleStatus.RECEIVED)
                throw new AppException.Validation("Only samples in RECEIVED status can be edited");
            if (s.getMaterial().equals(m) && s.getBatchNo().equals(b) && s.getReceivedAt().equals(at))
                throw new AppException.Validation("No changes to save");
            audit.log(c, u, "SAMPLE", id, "material", s.getMaterial(), m, why);
            audit.log(c, u, "SAMPLE", id, "batch_no", s.getBatchNo(), b, why);
            audit.log(c, u, "SAMPLE", id, "received_at", s.getReceivedAt(), at, why);
            s.setMaterial(m); s.setBatchNo(b); s.setReceivedAt(at);
            sampleDao.updateDetails(c, s);
            return null;
        });
    }

    public void transition(User user, long id, SampleStatus to, String reason) {
        transition(user, id, to, reason, null);
    }

    /** reauthAt: when the user last re-entered their password (needed for approval, valid 2 minutes). */
    public void transition(User user, long id, SampleStatus to, String reason, Instant reauthAt) {
        Tx.call(c -> {
            Sample s = sampleDao.findById(c, id).orElseThrow(() -> new AppException.NotFound("Sample not found"));
            SampleStatus from = s.getStatus();
            SampleStateMachine.Transition t = SampleStateMachine.find(from, to)
                .orElseThrow(() -> new AppException.Validation("Cannot move from " + from + " to " + to));
            if (!t.getRoles().contains(user.getRole()))
                throw new AppException.Forbidden("Your role cannot perform: " + t.getLabel());
            if (to == SampleStatus.APPROVED && !Reauth.isValid(reauthAt, Instant.now()))
                throw new AppException.Validation("Please re-enter your password to approve (valid for 2 minutes)");
            String why = AuditService.reason(reason, t.isNeedsReason());
            if (to == SampleStatus.REVIEWED) ensureResultsComplete(c, s);
            if (!sampleDao.updateStatusIf(c, id, from, to))
                throw new AppException.Validation("Sample was changed by someone else. Refresh and retry.");
            historyDao.insert(c, id, from, to, user.getId(), why);
            audit.log(c, user, "SAMPLE", id, "status", from, to, why);
            return null;
        });
    }

    private void ensureResultsComplete(Connection c, Sample s) throws SQLException {
        List<TestResult> results = resultDao.findBySample(c, s.getId());
        Set<Long> have = new HashSet<>();
        for (TestResult r : results) have.add(r.getTestDefId());
        boolean missing = specDao.findByMaterial(c, s.getMaterial()).stream().anyMatch(sp -> !have.contains(sp.getTestDefId()));
        if (results.isEmpty() || missing)
            throw new AppException.Validation("All required test results must be entered before review");
    }

    private static String req(String v, String label, int max) {
        if (v == null || v.isBlank()) throw new AppException.Validation(label + " is required");
        String t = v.trim();
        if (t.length() > max) throw new AppException.Validation(label + " must be at most " + max + " characters");
        return t;
    }

    private static LocalDateTime parseDate(String s) {
        try {
            LocalDateTime d = LocalDateTime.parse(s == null ? "" : s.trim());
            if (d.isAfter(LocalDateTime.now().plusDays(1))) throw new AppException.Validation("Received date cannot be in the future");
            return d;
        } catch (DateTimeParseException e) {
            throw new AppException.Validation("Received date/time is invalid");
        }
    }
}
