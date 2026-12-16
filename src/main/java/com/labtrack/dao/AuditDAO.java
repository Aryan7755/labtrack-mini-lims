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
}
