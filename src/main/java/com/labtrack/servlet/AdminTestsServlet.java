package com.labtrack.servlet;

import com.labtrack.model.*;
import com.labtrack.service.AdminService;
import com.labtrack.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/app/admin/tests")
public class AdminTestsServlet extends HttpServlet {
    private final AdminService svc = new AdminService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Long id = id(req.getParameter("edit"));
            if (id != null) {
                TestDefinition t = svc.test(u, id).orElseThrow(() -> new AppException.NotFound("Test not found"));
                fill(req, t.getId(), t.getName(), t.getUnit(), t.getMethod());
            }
            show(req, res, u);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        Long id = id(req.getParameter("id"));
        String name = req.getParameter("name"), unit = req.getParameter("unit"), method = req.getParameter("method");
        try {
            svc.saveTest(u, id, name, unit, method);
            Flash.ok(req, "Test saved");
            res.sendRedirect(req.getContextPath() + "/app/admin/tests");
        } catch (AppException.Validation e) {
            req.setAttribute("error", e.getMessage());
            fill(req, id, name, unit, method);
            show(req, res, u);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, User u) throws ServletException, IOException {
        Flash.pull(req);
        req.setAttribute("tests", svc.tests(u));
        req.getRequestDispatcher("/WEB-INF/views/admin-tests.jsp").forward(req, res);
    }
    private static void fill(HttpServletRequest req, Long id, String name, String unit, String method) {
        req.setAttribute("fId", id == null ? "" : id.toString());
        req.setAttribute("fName", name == null ? "" : name);
        req.setAttribute("fUnit", unit == null ? "" : unit);
        req.setAttribute("fMethod", method == null ? "" : method);
    }
    private static Long id(String s) {
        try { return s == null || s.isBlank() ? null : Long.valueOf(s.trim()); }
        catch (NumberFormatException e) { return null; }
    }
}
