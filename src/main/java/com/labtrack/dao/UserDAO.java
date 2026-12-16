package com.labtrack.dao;

import com.labtrack.model.*;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.util.*;

public class UserDAO {
    static User map(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getLong("id")); u.setUsername(r.getString("username"));
        u.setPasswordHash(r.getString("password_hash")); u.setFullName(r.getString("full_name"));
        u.setRole(Role.valueOf(r.getString("role"))); u.setActive(r.getBoolean("active"));
        u.setFailedLogins(r.getInt("failed_logins"));
        return u;
    }
    public Optional<User> findByUsername(Connection c, String name) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM users WHERE username=?", UserDAO::map, name);
    }
    public Optional<User> findById(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM users WHERE id=?", UserDAO::map, id);
    }
    public List<User> findAll(Connection c) throws SQLException {
        return Jdbc.query(c, "SELECT * FROM users ORDER BY id", UserDAO::map);
    }
    public void setFailedLogins(Connection c, long id, int n) throws SQLException {
        Jdbc.update(c, "UPDATE users SET failed_logins=? WHERE id=?", n, id);
    }
    public void updatePassword(Connection c, long id, String hash) throws SQLException {
        Jdbc.update(c, "UPDATE users SET password_hash=? WHERE id=?", hash, id);
    }
}
