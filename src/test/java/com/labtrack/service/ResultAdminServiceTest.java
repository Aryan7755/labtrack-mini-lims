package com.labtrack.service;

import com.labtrack.model.*;
import com.labtrack.util.AppException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class ResultAdminServiceTest {
    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8");
    static final SampleService samples = new SampleService();
    static final ResultService results = new ResultService();
    static final AdminService admin = new AdminService();
    static final User ANALYST = u(1, Role.ANALYST), REVIEWER = u(2, Role.REVIEWER), ADMIN = u(4, Role.ADMIN);
    // seeded Paracetamol specs: 1 pH 5.5-7, 2 Assay 98-101, 3 Moisture <=0.5, 4 Dissolution >=80, 5 Impurity A <=0.2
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
    static String batch() { return "B-" + UUID.randomUUID().toString().substring(0, 6); }
    static Sample inTesting(String material) {
        Sample s = samples.create(ANALYST, material, batch(), ts());
        samples.transition(ANALYST, s.getId(), SampleStatus.IN_TESTING, null);
        return s;
    }
    static Map<Long, ResultOutcome> outcomes(long id) {
        Map<Long, ResultOutcome> m = new HashMap<>();
        for (TestResult r : samples.detail(id).getResults()) m.put(r.getTestDefId(), r.getOutcome());
        return m;
    }

    @Test void outcomesIncludingBoundaries() {
        Sample s = inTesting("Paracetamol");
        results.save(ANALYST, s.getId(), Map.of(1L, "6.0", 2L, "97.9", 3L, "0.5", 4L, "80", 5L, "0.2001"));
        Map<Long, ResultOutcome> o = outcomes(s.getId());
        assertEquals(ResultOutcome.PASS, o.get(1L));
        assertEquals(ResultOutcome.FAIL, o.get(2L));
        assertEquals(ResultOutcome.PASS, o.get(3L));
        assertEquals(ResultOutcome.PASS, o.get(4L));
        assertEquals(ResultOutcome.FAIL, o.get(5L));
        SampleService.Detail d = samples.detail(s.getId());
        assertEquals(2, d.getOos());
        assertEquals(5, d.getRequired());
    }
    @Test void invalidInputSavesNothing() {
        Sample s = inTesting("Paracetamol");
        long id = s.getId();
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "6.0", 2L, "abc")));
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "6.12345")));
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "  ")));
        assertTrue(samples.detail(id).getResults().isEmpty());
    }
    @Test void overwriteUpdatesValueAndOutcome() {
        Sample s = inTesting("Paracetamol");
        results.save(ANALYST, s.getId(), Map.of(1L, "6.0"));
        results.save(ANALYST, s.getId(), Map.of(1L, "9.0"), "Transcription error");
        assertEquals(1, samples.detail(s.getId()).getResults().size());
        assertEquals(ResultOutcome.FAIL, outcomes(s.getId()).get(1L));
    }
    @Test void blockedUnlessInTesting() {
        Sample s = samples.create(ANALYST, "Paracetamol", batch(), ts());
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, s.getId(), Map.of(1L, "6.0")));
    }
    @Test void reviewNeedsAllResultsThenEditingLocks() {
        Sample s = inTesting("Paracetamol");
        long id = s.getId();
        results.save(ANALYST, id, Map.of(1L, "6.0", 2L, "99"));
        assertThrows(AppException.Validation.class, () -> samples.transition(REVIEWER, id, SampleStatus.REVIEWED, null));
        results.save(ANALYST, id, ALL_PASS, "Completing results");
        samples.transition(REVIEWER, id, SampleStatus.REVIEWED, null);
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, id, Map.of(1L, "6.1")));
        assertThrows(AppException.Validation.class, () -> results.form(ANALYST, id));
        samples.transition(REVIEWER, id, SampleStatus.IN_TESTING, "Recheck pH");
        results.save(ANALYST, id, Map.of(1L, "6.1"), "Value re-measured");
        assertEquals(0, outcomes(id).get(1L).compareTo(ResultOutcome.PASS));
    }
    @Test void onlyAnalystOrAdminEnterResults() {
        Sample s = inTesting("Paracetamol");
        assertThrows(AppException.Forbidden.class, () -> results.save(REVIEWER, s.getId(), Map.of(1L, "6.0")));
        assertThrows(AppException.Forbidden.class, () -> results.form(REVIEWER, s.getId()));
    }
    @Test void formListsSpecRows() {
        Sample s = inTesting("Paracetamol");
        ResultService.Form f = results.form(ANALYST, s.getId());
        assertEquals(5, f.getRows().size());
        assertTrue(f.getRows().stream().anyMatch(r -> r.getRange().equals("5.5 - 7")));
    }
    @Test void noSpecsBlocksEntry() {
        Sample s = inTesting("Unknownium");
        assertThrows(AppException.Validation.class, () -> results.save(ANALYST, s.getId(), Map.of(1L, "6.0")));
    }
    @Test void duplicateTestNameRejected() {
        admin.saveTest(ADMIN, null, "Hardness", "N", "Tablet tester");
        assertThrows(AppException.Validation.class, () -> admin.saveTest(ADMIN, null, "Hardness", "N", null));
        assertThrows(AppException.Validation.class, () -> admin.saveTest(ADMIN, null, " ", "N", null));
    }
    @Test void specValidationAndUpdate() {
        assertThrows(AppException.Validation.class, () -> admin.saveSpec(ADMIN, 1, "Aspirin", "", ""));
        assertThrows(AppException.Validation.class, () -> admin.saveSpec(ADMIN, 1, "Aspirin", "9", "5"));
        admin.saveSpec(ADMIN, 1, "Aspirin", "5", "7");
        admin.saveSpec(ADMIN, 1, "Aspirin", "5.5", "");
        assertEquals(">= 5.5", admin.spec(ADMIN, 1, "Aspirin").orElseThrow().getRange());
    }
    @Test void adminScreensAreAdminOnly() {
        assertThrows(AppException.Forbidden.class, () -> admin.tests(ANALYST));
        assertThrows(AppException.Forbidden.class, () -> admin.saveSpec(ANALYST, 1, "X", "1", "2"));
    }
}

