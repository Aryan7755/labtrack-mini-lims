package com.labtrack.servlet;

import com.labtrack.model.User;
import com.labtrack.service.ResultService;
import com.labtrack.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/app/results")
public class ResultServlet extends HttpServlet {
    private final ResultService svc = new ResultService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            render(req, res, u, id(req), null);
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            long id = id(req);
            Map<Long, String> vals = new HashMap<>();
            for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
                if (!e.getKey().startsWith("t_")) continue;
                try { vals.put(Long.parseLong(e.getKey().substring(2)), e.getValue()[0]); }
                catch (NumberFormatException ignored) { }
            }
            try {
                svc.save(u, id, vals, req.getParameter("reason"));
                Flash.ok(req, "Results saved");
                res.sendRedirect(req.getContextPath() + "/app/samples/view?id=" + id);
            } catch (AppException.Validation e) {
                render(req, res, u, id, e.getMessage());
            }
        } catch (AppException.Forbidden e) { res.sendError(403, e.getMessage()); }
        catch (AppException.NotFound e) { res.sendError(404, e.getMessage()); }
    }

    private void render(HttpServletRequest req, HttpServletResponse res, User u, long id, String error) throws ServletException, IOException {
        try {
            req.setAttribute("f", svc.form(u, id));
            req.setAttribute("error", error);
            req.getRequestDispatcher("/WEB-INF/views/results.jsp").forward(req, res);
        } catch (AppException.Validation e) {
            Flash.error(req, e.getMessage());
            res.sendRedirect(req.getContextPath() + "/app/samples/view?id=" + id);
        }
    }

    private static long id(HttpServletRequest req) {
        try { return Long.parseLong(req.getParameter("id")); }
        catch (NumberFormatException e) { throw new AppException.NotFound("Sample not found"); }
    }
}

