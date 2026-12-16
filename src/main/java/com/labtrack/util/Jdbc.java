package com.labtrack.util;

import java.sql.*;
import java.util.*;

public final class Jdbc {
    @FunctionalInterface public interface RowMap<T> { T map(ResultSet r) throws SQLException; }

    private static void bind(PreparedStatement p, Object[] a) throws SQLException {
        for (int i = 0; i < a.length; i++) p.setObject(i + 1, a[i]);
    }
    public static <T> List<T> query(Connection c, String sql, RowMap<T> m, Object... a) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, a);
            try (ResultSet r = p.executeQuery()) {
                List<T> l = new ArrayList<>();
                while (r.next()) l.add(m.map(r));
                return l;
            }
        }
    }
    public static <T> Optional<T> one(Connection c, String sql, RowMap<T> m, Object... a) throws SQLException {
        List<T> l = query(c, sql, m, a);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }
    public static int update(Connection c, String sql, Object... a) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) { bind(p, a); return p.executeUpdate(); }
    }
    public static long insert(Connection c, String sql, Object... a) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(p, a);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        }
    }
    private Jdbc() {}
}
