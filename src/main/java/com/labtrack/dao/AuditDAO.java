package com.labtrack.dao;

import com.labtrack.model.AuditEntry;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AuditDAO {
    static AuditEntry map(ResultSet r) throws SQLException {
        AuditEntry a = new AuditEntry();
        a.setId(r.getLong("id")); a.setEntityType(r.getString("entity_type")); a.setEntityId(r.getLong("entity_id"));
        a.setFieldName(r.getString("field_name")); a.setOldValue(r.getString("old_value")); a.setNewValue(r.getString("new_value"));
        a.setChangedBy(r.getLong("changed_by")); a.setChangedAt(r.getObject("changed_at", LocalDateTime.class));
        a.setReason(r.getString("reason"));
        return a;
    }
    public long insert(Connection c, AuditEntry a) throws SQLException {
        return Jdbc.insert(c, "INSERT INTO audit_log (entity_type,entity_id,field_name,old_value,new_value,changed_by,reason) VALUES (?,?,?,?,?,?,?)",
            a.getEntityType(), a.getEntityId(), a.getFieldName(), a.getOldValue(), a.getNewValue(), a.getChangedBy(), a.getReason());
    }
    public List<AuditEntry> findByEntity(Connection c, String type, long id) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM audit_log WHERE entity_type=? AND entity_id=? ORDER BY id DESC", AuditDAO::map, type, id);
    }
    public List<AuditEntry> findRecent(Connection c, int limit) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM audit_log ORDER BY id DESC LIMIT ?", AuditDAO::map, limit);
    }

    public List<AuditEntry> search(Connection c, String sampleCode, Long userId, int limit) throws SQLException {
        String like = sampleCode == null ? null : "%" + sampleCode + "%";
        return Jdbc.query(c,
            "SELECT a.*, u.full_name, s.sample_code FROM audit_log a JOIN users u ON u.id=a.changed_by " +
            "LEFT JOIN samples s ON s.id=a.entity_id AND a.entity_type IN ('SAMPLE','RESULT') " +
            "WHERE (? IS NULL OR s.sample_code LIKE ?) AND (? IS NULL OR a.changed_by=?) ORDER BY a.id DESC LIMIT ?",
            r -> {
                AuditEntry e = map(r);
                e.setChangedByName(r.getString("full_name"));
                e.setSampleCode(r.getString("sample_code"));
                return e;
            }, like, like, userId, userId, limit);
    }
}
