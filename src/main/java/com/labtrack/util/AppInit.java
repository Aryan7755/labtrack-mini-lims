package com.labtrack.util;

import com.labtrack.dao.UserDAO;
import com.labtrack.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;

@WebListener
public class AppInit implements ServletContextListener {
    public void contextInitialized(ServletContextEvent e) {
        try (Connection c = DB.get()) {
            UserDAO dao = new UserDAO();
            for (User u : dao.findAll(c)) {
                if ("CHANGE_ME".equals(u.getPasswordHash())) {
                    dao.updatePassword(c, u.getId(), BCrypt.hashpw("Lab@1234", BCrypt.gensalt(10)));
                }
            }
        } catch (Exception ex) {
            e.getServletContext().log("Seed password init failed", ex);
        }
    }
}
