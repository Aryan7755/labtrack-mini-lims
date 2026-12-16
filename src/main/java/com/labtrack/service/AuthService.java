package com.labtrack.service;

import com.labtrack.dao.UserDAO;
import com.labtrack.model.User;
import com.labtrack.util.AppException;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class AuthService {
    static final int MAX_FAILS = 5;
    private final UserDAO dao;

    public AuthService() { this(new UserDAO()); }
    public AuthService(UserDAO dao) { this.dao = dao; }

    public User authenticate(Connection c, String username, String password) throws SQLException {
        if (username == null || password == null) throw new AppException.Forbidden("Invalid credentials");
        User u = dao.findByUsername(c, username).orElse(null);
        if (u == null || !u.isActive()) throw new AppException.Forbidden("Invalid credentials");
        if (u.getFailedLogins() >= MAX_FAILS) throw new AppException.Forbidden("Account locked. Contact admin.");
        if (!BCrypt.checkpw(password, u.getPasswordHash())) {
            dao.setFailedLogins(c, u.getId(), u.getFailedLogins() + 1);
            throw new AppException.Forbidden("Invalid credentials");
        }
        if (u.getFailedLogins() > 0) dao.setFailedLogins(c, u.getId(), 0);
        return u;
    }
}
