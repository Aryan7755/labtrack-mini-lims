package com.labtrack.service;

import com.labtrack.model.*;
import com.labtrack.util.AppException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class AuditReauthTest {
    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8");
    static final SampleService samples = new SampleService();
    static final ResultService results = new ResultService();
    static final AuditService audit = new AuditService();
    static final User ANALYST = u(1, Role.ANALYST), REVIEWER = u(2, Role.REVIEWER),
                      APPROVER = u(3, Role.APPROVER), ADMIN = u(4, Role.ADMIN);
    static final Map<Long, String> ALL_PASS = Map.of(1L, "6.0", 2L, "99.5", 3L, "0.1", 4L, "90", 5L, "0.05");

    static User u(long id, Role r) { User x = new User(); x.setId(id); x.setRole(r); x.setActive(true); return x; }

    @BeforeAll static void init() {
        Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
            .locations("classpath:db/migration").load().migrate();
        System.setProperty("DB_URL", mysql.getJdbcUrl());
        System.setProperty("DB_USER", mysql.getUsername());
        System.setProperty("DB_PASS", mysql.getPassword());
    }

    static String ts() { return LocalDateTime.now().minusHours(1).withSecond(0).withNano(0).toString(); }
    static Sample newSample() { return samples.create(ANALYST, "Paracetamol", "B-" + UUID.randomUUID().toString().substring(0, 6), ts()); }
    static Sample inTesting() {
        Sample s = newSample();
        samples.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        return s;
    }
    static Sample reviewed() {
        Sample s = inTesting();
        results.save(ANALYST, s.getId(), ALL_PASS);
        samples.transition(REVIEWER, s.getId(), SampleStatus.REVIEWED, null);
        return s;
    }
    static List<AuditEntry> rows(Sample s) {
        return audit.search(ADMIN, s.getSampleCode(), null).stream().filter(a -> a.getEntityId().equals(s.getId())).toList();
    }
    static SampleStatus status(long id) { return samples.detail(id).getSample().getStatus(); }

    @Test void createEditAndStatusAreAudited() {
        Sample s = newSample();
        samples.update(ANALYST, s.getId(), "Ibuprofen", s.getBatchNo(), s.getReceivedAt().toString(), "Wrong material entered");
        samples.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        List<AuditEntry> a = rows(s);
        assertTrue(a.stream().anyMatch(x -> "created".equals(x.getFieldName()) && s.getSampleCode().equals(x.getNewValue())));
        assertTrue(a.stream().anyMatch(x -> "material".equals(x.getFieldName()) && "Paracetamol".equals(x.getOldValue())
            && "Ibuprofen".equals(x.getNewValue()) && "Wrong material entered".equals(x.getReason())));
        assertTrue(a.stream().anyMatch(x -> "status".equals(x.getFieldName()) && "RECEIVED".equals(x.getOldValue())
            && "IN_TESTING".equals(x.getNewValue())));
        assertEquals("Anita Analyst", a.get(0).getChangedByName());
    }
    @Test void editNeedsReasonAndARealChange() {
        Sample s = newSample();
        String at = s.getReceivedAt().toString();
        assertThrows(AppException.Validation.class, () -> samples.update(ANALYST, s.getId(), "Ibuprofen", s.getBatchNo(), at, " "));
        assertThrows(AppException.Validation.class, () -> samples.update(ANALYST, s.getId(), s.getMaterial(), s.getBatchNo(), at, "No-op"));
        assertEquals("Paracetamol", samples.detail(s.getId()).getSample().getMaterial());
    }
    @Test void resultChangesAreAuditedAndNeedAReason() {
        Sample s = inTesting();
        long id = s.getId();
        results.save(ANALYST, id, Map.of(1L, "6.0"));
        int n = rows(s).size();
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "6.0")));
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "9.0")));
        assertEquals(n, rows(s).size());
        results.save(ANALYST, id, Map.of(1L, "9.0"), "Transcription error");
        List<AuditEntry> a = rows(s);
        assertTrue(a.stream().anyMatch(x -> "pH".equals(x.getFieldName()) && x.getOldValue() == null && "6".equals(x.getNewValue())));
        assertTrue(a.stream().anyMatch(x -> "pH".equals(x.getFieldName()) && "6".equals(x.getOldValue())
            && "9".equals(x.getNewValue()) && "Transcription error".equals(x.getReason())));
    }
    @Test void approvalNeedsFreshReauth() {
        Sample s = reviewed();
        long id = s.getId();
        assertThrows(AppException.Validation.class, () -> samples.transition(APPROVER, id, SampleStatus.APPROVED, null));
        assertThrows(AppException.Validation.class, () -> samples.transition(APPROVER, id, SampleStatus.APPROVED, null, Instant.now().minusSeconds(180)));
        assertEquals(SampleStatus.REVIEWED, status(id));
        samples.transition(APPROVER, id, SampleStatus.APPROVED, null, Instant.now().minusSeconds(30));
        assertEquals(SampleStatus.APPROVED, status(id));
    }
    @Test void rejectNeedsNoReauthAndAnalystStaysForbidden() {
        Sample s = reviewed();
        long id = s.getId();
        assertThrows(AppException.Forbidden.class, () -> samples.transition(ANALYST, id, SampleStatus.APPROVED, null, Instant.now()));
        samples.transition(REVIEWER, id, SampleStatus.IN_TESTING, "Retest needed");
        assertEquals(SampleStatus.IN_TESTING, status(id));
    }
    @Test void auditViewFiltersAndPermissions() {
        Sample s = newSample();
        assertThrows(AppException.Forbidden.class, () -> audit.search(ANALYST, null, null));
        assertThrows(AppException.Forbidden.class, () -> audit.users(ANALYST));
        assertFalse(audit.search(REVIEWER, s.getSampleCode(), 1L).isEmpty());
        assertTrue(audit.search(REVIEWER, s.getSampleCode(), 2L).stream().noneMatch(a -> a.getEntityId().equals(s.getId())));
        assertTrue(audit.search(APPROVER, "LT-", null).size() >= 1);
    }
}
