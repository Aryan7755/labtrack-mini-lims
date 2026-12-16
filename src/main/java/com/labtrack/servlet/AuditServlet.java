package com.labtrack.servlet;

import com.labtrack.model.User;
import com.labtrack.service.AuditService;
import com.labtrack.util.AppException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/app/audit")
public class AuditServlet extends HttpServlet {
    private final AuditService svc = new AuditService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Long uid = null;
            try { uid = Long.valueOf(req.getParameter("user").trim()); } catch (Exception ignored) { }
            String sample = req.getParameter("sample") == null ? "" : req.getParameter("sample").trim();
            req.setAttribute("rows", svc.search(u, sample, uid));
            req.setAttribute("users", svc.users(u));
            req.setAttribute("fSample", sample);
            req.setAttribute("fUser", uid == null ? "" : uid.toString());
            req.getRequestDispatcher("/WEB-INF/views/audit.jsp").forward(req, res);
        } catch (AppException.Forbidden e) {
            res.sendError(403, e.getMessage());
        }
    }
}
