package com.labtrack.dao;

import com.labtrack.model.SpecLimit;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.util.*;

public class SpecLimitDAO {
    static SpecLimit map(ResultSet r) throws SQLException {
        SpecLimit s = new SpecLimit();
        s.setId(r.getLong("id")); s.setTestDefId(r.getLong("test_def_id"));
        s.setMaterial(r.getString("material")); s.setMinValue(r.getBigDecimal("min_value"));
        s.setMaxValue(r.getBigDecimal("max_value")); s.setRuleScript(r.getString("rule_script"));
        return s;
    }
    public Optional<SpecLimit> find(Connection c, long testDefId, String material) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM spec_limits WHERE test_def_id=? AND material=?", SpecLimitDAO::map, testDefId, material);
    }
    public List<SpecLimit> findByMaterial(Connection c, String material) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM spec_limits WHERE material=?", SpecLimitDAO::map, material);
    }
    public List<SpecLimit> findAll(Connection c) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM spec_limits ORDER BY material, test_def_id", SpecLimitDAO::map);
    }
    public void upsert(Connection c, SpecLimit s) throws SQLException {
        Jdbc.update(c, "INSERT INTO spec_limits (test_def_id,material,min_value,max_value,rule_script) VALUES (?,?,?,?,?) " +
            "ON DUPLICATE KEY UPDATE min_value=VALUES(min_value), max_value=VALUES(max_value), rule_script=VALUES(rule_script)",
            s.getTestDefId(), s.getMaterial(), s.getMinValue(), s.getMaxValue(), s.getRuleScript());
    }
}
