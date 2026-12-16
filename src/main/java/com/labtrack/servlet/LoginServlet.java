package com.labtrack.servlet;

import com.labtrack.model.User;
import com.labtrack.service.AuthService;
import com.labtrack.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("user") != null) {
            res.sendRedirect(req.getContextPath() + "/app/home");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try (Connection c = DB.get()) {
            User u = auth.authenticate(c, req.getParameter("username"), req.getParameter("password"));
            u.setPasswordHash(null);
            req.changeSessionId();
            req.getSession().setAttribute("user", u);
            res.sendRedirect(req.getContextPath() + "/app/home");
        } catch (AppException.Forbidden e) {
            res.setStatus(401);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
