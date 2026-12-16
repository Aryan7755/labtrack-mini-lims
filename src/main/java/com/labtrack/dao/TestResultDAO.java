package com.labtrack.dao;

import com.labtrack.model.*;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class TestResultDAO {
    static TestResult map(ResultSet r) throws SQLException {
        TestResult t = new TestResult();
        t.setId(r.getLong("id")); t.setSampleId(r.getLong("sample_id")); t.setTestDefId(r.getLong("test_def_id"));
        t.setResultValue(r.getBigDecimal("result_value")); t.setOutcome(ResultOutcome.valueOf(r.getString("outcome")));
        t.setEnteredBy(r.getLong("entered_by")); t.setEnteredAt(r.getObject("entered_at", LocalDateTime.class));
        t.setTestName(r.getString("name")); t.setUnit(r.getString("unit"));
        return t;
    }
    public void upsert(Connection c, TestResult t) throws SQLException {
        Jdbc.update(c, "INSERT INTO test_results (sample_id,test_def_id,result_value,outcome,entered_by) VALUES (?,?,?,?,?) " +
            "ON DUPLICATE KEY UPDATE result_value=VALUES(result_value), outcome=VALUES(outcome), entered_by=VALUES(entered_by), entered_at=CURRENT_TIMESTAMP",
            t.getSampleId(), t.getTestDefId(), t.getResultValue(), t.getOutcome().name(), t.getEnteredBy());
    }
    public List<TestResult> findBySample(Connection c, long sampleId) throws SQLException {
        return Jdbc.query(c, "SELECT r.*, d.name, d.unit FROM test_results r JOIN test_definitions d ON d.id=r.test_def_id WHERE r.sample_id=? ORDER BY d.name",
            TestResultDAO::map, sampleId);
    }
    public Optional<TestResult> find(Connection c, long sampleId, long testDefId) throws SQLException {
        return Jdbc.one(c, "SELECT r.*, d.name, d.unit FROM test_results r JOIN test_definitions d ON d.id=r.test_def_id WHERE r.sample_id=? AND r.test_def_id=?",
            TestResultDAO::map, sampleId, testDefId);
    }
}
