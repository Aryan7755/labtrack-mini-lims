package com.labtrack.util;

import com.zaxxer.hikari.*;
import java.sql.*;

public final class DB {
    private static final HikariDataSource DS;
    static {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(env("DB_URL", "jdbc:mysql://localhost:3306/labtrack?allowPublicKeyRetrieval=true"));
        cfg.setUsername(env("DB_USER", "root"));
        cfg.setPassword(env("DB_PASS", "root"));
        cfg.setMaximumPoolSize(10);
        DS = new HikariDataSource(cfg);
    }
    private static String env(String k, String d) { String v = System.getProperty(k, System.getenv(k)); return v == null ? d : v; }
    public static Connection get() throws SQLException { return DS.getConnection(); }
    private DB() {}
}

