package com.labtrack.service;

import com.labtrack.dao.*;
import com.labtrack.model.*;
import com.labtrack.util.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AuditService {
    private final AuditDAO dao;

    public AuditService() { this(new AuditDAO()); }
    public AuditService(AuditDAO dao) { this.dao = dao; }

    /** Writes inside the caller's transaction. Does nothing when old and new are equal. */
    public void log(Connection c, User u, String type, long entityId, String field, Object oldV, Object newV, String reason) throws SQLException {
        String o = text(oldV), n = text(newV);
        if (Objects.equals(o, n)) return;
        AuditEntry a = new AuditEntry();
        a.setEntityType(type); a.setEntityId(entityId); a.setFieldName(field);
        a.setOldValue(o); a.setNewValue(n); a.setChangedBy(u.getId()); a.setReason(reason);
        dao.insert(c, a);
    }

    static String text(Object v) {
        if (v == null) return null;
        if (v instanceof BigDecimal b) return b.stripTrailingZeros().toPlainString();
        if (v instanceof LocalDateTime d) return d.toString().replace('T', ' ');
        return v.toString();
    }

    public static String reason(String raw, boolean required) {
        String t = raw == null || raw.isBlank() ? null : raw.trim();
        if (t == null && required) throw new AppException.Validation("A reason for the change is required");
        if (t != null && t.length() > 255) throw new AppException.Validation("Reason must be at most 255 characters");
        return t;
    }

    public static boolean canView(User u) { return u.getRole() != Role.ANALYST; }

    public List<AuditEntry> search(User u, String sampleCode, Long userId) {
        requireView(u);
        String code = sampleCode == null || sampleCode.isBlank() ? null : sampleCode.trim();
        return Tx.call(c -> dao.search(c, code, userId, 200));
    }

    public List<User> users(User u) {
        requireView(u);
        return Tx.call(c -> new UserDAO().findAll(c));
    }

    private static void requireView(User u) {
        if (!canView(u)) throw new AppException.Forbidden("Audit trail is not available for your role");
    }
}
