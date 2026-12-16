package com.labtrack.servlet;

import com.labtrack.model.User;
import com.labtrack.service.AdminService;
import com.labtrack.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/app/admin/specs")
public class AdminSpecsServlet extends HttpServlet {
    private final AdminService svc = new AdminService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Long tid = id(req.getParameter("testId"));
            String mat = req.getParameter("material");
            if (tid != null && mat != null) {
                svc.spec(u, tid, mat).ifPresent(r ->
                    fill(req, String.valueOf(r.getSpec().getTestDefId()), r.getSpec().getMaterial(), r.getMinText(), r.getMaxText()));
            }
            show(req, res, u);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String tid = req.getParameter("testDefId"), mat = req.getParameter("material");
        String min = req.getParameter("minValue"), max = req.getParameter("maxValue");
        try {
            Long id = id(tid);
            if (id == null) throw new AppException.Validation("Select a test");
            svc.saveSpec(u, id, mat, min, max);
            Flash.ok(req, "Specification saved");
            res.sendRedirect(req.getContextPath() + "/app/admin/specs");
        } catch (AppException.Validation e) {
            req.setAttribute("error", e.getMessage());
            fill(req, tid, mat, min, max);
            show(req, res, u);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, User u) throws ServletException, IOException {
        Flash.pull(req);
        var rows = svc.specs(u);
        req.setAttribute("specs", rows);
        req.setAttribute("tests", svc.tests(u));
        req.setAttribute("materials", rows.stream().map(r -> r.getSpec().getMaterial()).distinct().toList());
        req.getRequestDispatcher("/WEB-INF/views/admin-specs.jsp").forward(req, res);
    }
    private static void fill(HttpServletRequest req, String tid, String mat, String min, String max) {
        req.setAttribute("fTestId", tid == null ? "" : tid);
        req.setAttribute("fMaterial", mat == null ? "" : mat);
        req.setAttribute("fMin", min == null ? "" : min);
        req.setAttribute("fMax", max == null ? "" : max);
    }
    private static Long id(String s) {
        try { return s == null || s.isBlank() ? null : Long.valueOf(s.trim()); }
        catch (NumberFormatException e) { return null; }
    }
}
