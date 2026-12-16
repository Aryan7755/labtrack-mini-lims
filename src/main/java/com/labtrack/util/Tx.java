package com.labtrack.util;

import java.sql.*;

public final class Tx {
    @FunctionalInterface public interface Work<T> { T run(Connection c) throws Exception; }

    public static <T> T call(Work<T> w) {
        try (Connection c = DB.get()) {
            c.setAutoCommit(false);
            try {
                T r = w.run(c);
                c.commit();
                return r;
            } catch (Exception e) {
                c.rollback();
                throw e instanceof RuntimeException re ? re : new RuntimeException(e);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
    private Tx() {}
}
