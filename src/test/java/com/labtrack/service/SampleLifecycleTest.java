package com.labtrack.service;

import com.labtrack.model.*;
import com.labtrack.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class SampleLifecycleTest {
    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8");
    static final SampleService svc = new SampleService();
    static final User ANALYST = u(1, Role.ANALYST), REVIEWER = u(2, Role.REVIEWER),
                      APPROVER = u(3, Role.APPROVER), ADMIN = u(4, Role.ADMIN);

    static User u(long id, Role r) { User x = new User(); x.setId(id); x.setRole(r); x.setActive(true); return x; }

    @BeforeAll static void init() {
        Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
            .locations("classpath:db/migration").load().migrate();
        System.setProperty("DB_URL", mysql.getJdbcUrl());
        System.setProperty("DB_USER", mysql.getUsername());
        System.setProperty("DB_PASS", mysql.getPassword());
    }

    static String ts() { return LocalDateTime.now().minusHours(1).withSecond(0).withNano(0).toString(); }
    static Sample newSample() { return svc.create(ANALYST, "Paracetamol", "B-" + UUID.randomUUID().toString().substring(0, 6), ts()); }
    static void addResults(long id) throws Exception {
        try (Connection c = DriverManager.getConnection(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())) {
            Jdbc.update(c, "INSERT INTO test_results (sample_id,test_def_id,result_value,outcome,entered_by) SELECT ?, id, 1, 'PASS', 1 FROM test_definitions", id);
        }
    }
    static Sample inTesting() {
        Sample s = newSample();
        svc.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        return s;
    }
    static Sample reviewed() throws Exception {
        Sample s = inTesting();
        addResults(s.getId());
        svc.transition(REVIEWER, s.getId(), SampleStatus.REVIEWED, null);
        return s;
    }
    static SampleStatus status(long id) { return svc.detail(id).getSample().getStatus(); }

    @Test void happyPath() throws Exception {
        Sample s = newSample();
        assertEquals(SampleStatus.RECEIVED, s.getStatus());
        assertTrue(s.getSampleCode().startsWith("LT-"));
        svc.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        assertThrows(AppException.Validation.class, () -> svc.transition(REVIEWER, s.getId(), SampleStatus.REVIEWED, null));
        addResults(s.getId());
        svc.transition(REVIEWER, s.getId(), SampleStatus.REVIEWED, null);
        svc.transition(APPROVER, s.getId(), SampleStatus.APPROVED, null, java.time.Instant.now());
        SampleService.Detail d = svc.detail(s.getId());
        assertEquals(SampleStatus.APPROVED, d.getSample().getStatus());
        assertEquals(4, d.getHistory().size());
    }
    @Test void analystCannotApprove() throws Exception {
        Sample s = reviewed();
        assertThrows(AppException.Forbidden.class, () -> svc.transition(ANALYST, s.getId(), SampleStatus.APPROVED, null));
        assertEquals(SampleStatus.REVIEWED, status(s.getId()));
    }
    @Test void rejectNeedsReasonAndReturnsToTesting() throws Exception {
        Sample s = reviewed();
        assertThrows(AppException.Validation.class, () -> svc.transition(REVIEWER, s.getId(), SampleStatus.IN_TESTING, "  "));
        svc.transition(REVIEWER, s.getId(), SampleStatus.IN_TESTING, "Retest pH");
        assertEquals(SampleStatus.IN_TESTING, status(s.getId()));
    }
    @Test void cannotSkipStates() {
        Sample s = newSample();
        assertThrows(AppException.Validation.class, () -> svc.transition(ADMIN, s.getId(), SampleStatus.APPROVED, null));
    }
    @Test void editAllowedOnlyWhileReceived() {
        Sample s = newSample();
        svc.update(ANALYST, s.getId(), "Ibuprofen", "B9", ts(), "Typo fix");
        assertEquals("Ibuprofen", svc.detail(s.getId()).getSample().getMaterial());
        svc.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        assertThrows(AppException.Validation.class, () -> svc.update(ANALYST, s.getId(), "X", "Y", ts(), "Why"));
    }
    @Test void onlyAnalystOrAdminRegister() {
        assertThrows(AppException.Forbidden.class, () -> svc.create(REVIEWER, "X", "B", ts()));
    }
    @Test void blankMaterialRejected() {
        assertThrows(AppException.Validation.class, () -> svc.create(ANALYST, " ", "B", ts()));
    }
    @Test void codesAreUnique() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 3; i++) codes.add(newSample().getSampleCode());
        assertEquals(3, codes.size());
    }
    @Test void listPaginates() {
        for (int i = 0; i < 11; i++) newSample();
        SampleService.Page p = svc.list("", null, 1);
        assertEquals(10, p.getItems().size());
        assertTrue(p.getPages() >= 2);
    }
}

