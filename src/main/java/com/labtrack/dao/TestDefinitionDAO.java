package com.labtrack.dao;

import com.labtrack.model.TestDefinition;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.util.*;

public class TestDefinitionDAO {
    static TestDefinition map(ResultSet r) throws SQLException {
        TestDefinition t = new TestDefinition();
        t.setId(r.getLong("id")); t.setName(r.getString("name"));
        t.setUnit(r.getString("unit")); t.setMethod(r.getString("method"));
        return t;
    }
    public List<TestDefinition> findAll(Connection c) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM test_definitions ORDER BY name", TestDefinitionDAO::map);
    }
    public Optional<TestDefinition> findById(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM test_definitions WHERE id=?", TestDefinitionDAO::map, id);
    }
    public long insert(Connection c, TestDefinition t) throws SQLException {
        return Jdbc.insert(c, "INSERT INTO test_definitions (name,unit,method) VALUES (?,?,?)", t.getName(), t.getUnit(), t.getMethod());
    }
    public void update(Connection c, TestDefinition t) throws SQLException {
        Jdbc.update(c, "UPDATE test_definitions SET name=?, unit=?, method=? WHERE id=?", t.getName(), t.getUnit(), t.getMethod(), t.getId());
    }
}
