package com.labtrack.servlet;

import com.labtrack.model.*;
import com.labtrack.service.*;
import com.labtrack.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/app/reauth")
public class ReauthServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final SampleService samples = new SampleService();
    private final AuditService audit = new AuditService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Sample s = check(u, req, res);
            if (s != null) show(req, res, s);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Sample s = check(u, req, res);
            if (s == null) return;
            try (Connection c = DB.get()) {
                auth.authenticate(c, u.getUsername(), req.getParameter("password"));
                audit.log(c, u, "SAMPLE", s.getId(), "reauthentication", null, "password confirmed for approval", null);
            } catch (AppException.Forbidden e) {
                res.setStatus(401);
                req.setAttribute("error", e.getMessage());
                show(req, res, s);
                return;
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            HttpSession hs = req.getSession();
            hs.setAttribute("reauthAt", System.currentTimeMillis());
            hs.setAttribute("reauthId", s.getId());
            Flash.ok(req, "Identity confirmed. You have 2 minutes to approve.");
            res.sendRedirect(req.getContextPath() + "/app/samples/view?id=" + s.getId());
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    private Sample check(User u, HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (u.getRole() != Role.APPROVER && u.getRole() != Role.ADMIN)
            throw new AppException.Forbidden("Only approvers can approve");
        long id;
        try { id = Long.parseLong(req.getParameter("id")); }
        catch (NumberFormatException e) { throw new AppException.NotFound("Sample not found"); }
        Sample s = samples.detail(id).getSample();
        if (s.getStatus() != SampleStatus.REVIEWED) {
            Flash.error(req, "Only REVIEWED samples can be approved");
            res.sendRedirect(req.getContextPath() + "/app/samples/view?id=" + id);
            return null;
        }
        return s;
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Sample s) throws ServletException, IOException {
        req.setAttribute("sample", s);
        req.getRequestDispatcher("/WEB-INF/views/reauth.jsp").forward(req, res);
    }
}
