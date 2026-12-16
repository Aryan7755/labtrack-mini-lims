package com.labtrack.servlet;

import com.labtrack.model.*;
import com.labtrack.service.*;
import com.labtrack.util.AppException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

@WebServlet("/app/samples/*")
public class SampleServlet extends HttpServlet {
    private final SampleService svc = new SampleService();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { handle(req, res, false); }
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { handle(req, res, true); }

    private void handle(HttpServletRequest req, HttpServletResponse res, boolean post) throws ServletException, IOException {
        String p = req.getPathInfo() == null ? "/" : req.getPathInfo();
        User u = (User) req.getSession().getAttribute("user");
        try {
            switch (p) {
                case "/" -> { if (post) res.sendError(405); else list(req, res); }
                case "/new" -> { requireRegistrar(u); if (post) create(u, req, res); else form(req, res, null, null); }
                case "/view" -> { if (post) res.sendError(405); else view(u, req, res); }
                case "/edit" -> edit(u, req, res, post);
                case "/transition" -> { if (post) transition(u, req, res); else res.sendError(405); }
                default -> res.sendError(404);
            }
        } catch (AppException.Forbidden e) {
            res.sendError(403, e.getMessage());
        } catch (AppException.NotFound e) {
            res.sendError(404, e.getMessage());
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        SampleStatus st = parseStatus(req.getParameter("status"));
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) { }
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        req.setAttribute("pg", svc.list(q, st, page));
        req.setAttribute("q", q);
        req.setAttribute("fStatus", st == null ? "" : st.name());
        req.setAttribute("statuses", Arrays.stream(SampleStatus.values()).map(Enum::name).toList());
        req.getRequestDispatcher("/WEB-INF/views/samples.jsp").forward(req, res);
    }

    private void view(User u, HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        SampleService.Detail d = svc.detail(id(req));
        Sample s = d.getSample();
        req.setAttribute("d", d);
        req.setAttribute("transitions", SampleStateMachine.availableFor(s.getStatus(), u.getRole()));
        req.setAttribute("canEdit", SampleService.canRegister(u) && s.getStatus() == SampleStatus.RECEIVED);
        req.setAttribute("reauthActive", reauthAt(req, s.getId()) != null);
        req.setAttribute("canResults", ResultService.canEnter(u) && s.getStatus() == SampleStatus.IN_TESTING);
        HttpSession hs = req.getSession();
        for (String k : new String[]{"flashOk", "flashError"}) {
            Object v = hs.getAttribute(k);
            if (v != null) { req.setAttribute(k, v); hs.removeAttribute(k); }
        }
        req.getRequestDispatcher("/WEB-INF/views/sample-detail.jsp").forward(req, res);
    }

    private void form(HttpServletRequest req, HttpServletResponse res, Sample s, String error) throws ServletException, IOException {
        req.setAttribute("sample", s);
        req.setAttribute("error", error);
        req.setAttribute("materials", svc.materials());
        req.setAttribute("defaultReceivedAt", LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).toString());
        req.getRequestDispatcher("/WEB-INF/views/sample-form.jsp").forward(req, res);
    }

    private void create(User u, HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Sample s = svc.create(u, req.getParameter("material"), req.getParameter("batchNo"), req.getParameter("receivedAt"));
            req.getSession().setAttribute("flashOk", "Sample " + s.getSampleCode() + " registered");
            redirectView(req, res, s.getId());
        } catch (AppException.Validation e) {
            form(req, res, null, e.getMessage());
        }
    }

    private void edit(User u, HttpServletRequest req, HttpServletResponse res, boolean post) throws ServletException, IOException {
        requireRegistrar(u);
        long id = id(req);
        SampleService.Detail d = svc.detail(id);
        if (d.getSample().getStatus() != SampleStatus.RECEIVED) {
            req.getSession().setAttribute("flashError", "Only samples in RECEIVED status can be edited");
            redirectView(req, res, id);
            return;
        }
        if (!post) { form(req, res, d.getSample(), null); return; }
        try {
            svc.update(u, id, req.getParameter("material"), req.getParameter("batchNo"), req.getParameter("receivedAt"), req.getParameter("reason"));
            req.getSession().setAttribute("flashOk", "Sample updated");
            redirectView(req, res, id);
        } catch (AppException.Validation e) {
            form(req, res, d.getSample(), e.getMessage());
        }
    }

    private void transition(User u, HttpServletRequest req, HttpServletResponse res) throws IOException {
        long id = id(req);
        SampleStatus to = parseStatus(req.getParameter("to"));
        if (to == null) { res.sendError(400, "Invalid status"); return; }
        try {
            Instant ra = reauthAt(req, id);
            req.getSession().removeAttribute("reauthAt");
            req.getSession().removeAttribute("reauthId");
            svc.transition(u, id, to, req.getParameter("reason"), ra);
            req.getSession().setAttribute("flashOk", "Status changed to " + to);
        } catch (AppException.Validation e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        redirectView(req, res, id);
    }

    static Instant reauthAt(HttpServletRequest req, long sampleId) {
        HttpSession hs = req.getSession();
        Object at = hs.getAttribute("reauthAt"), rid = hs.getAttribute("reauthId");
        if (!(at instanceof Long) || !(rid instanceof Long) || (Long) rid != sampleId) return null;
        Instant t = Instant.ofEpochMilli((Long) at);
        return Reauth.isValid(t, Instant.now()) ? t : null;
    }

    private static void requireRegistrar(User u) {
        if (!SampleService.canRegister(u)) throw new AppException.Forbidden("Only analysts can register or edit samples");
    }
    private static long id(HttpServletRequest req) {
        try { return Long.parseLong(req.getParameter("id")); }
        catch (NumberFormatException e) { throw new AppException.NotFound("Sample not found"); }
    }
    private static SampleStatus parseStatus(String s) {
        try { return s == null || s.isBlank() ? null : SampleStatus.valueOf(s); }
        catch (IllegalArgumentException e) { return null; }
    }
    private static void redirectView(HttpServletRequest req, HttpServletResponse res, long id) throws IOException {
        res.sendRedirect(req.getContextPath() + "/app/samples/view?id=" + id);
    }
}


