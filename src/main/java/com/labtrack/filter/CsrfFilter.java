package com.labtrack.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

@WebFilter("/*")
public class CsrfFilter implements Filter {
    private static final SecureRandom RNG = new SecureRandom();

    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(true);
        String tok = (String) s.getAttribute("csrf");
        if (tok == null) {
            byte[] b = new byte[24];
            RNG.nextBytes(b);
            tok = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            s.setAttribute("csrf", tok);
        }
        if ("POST".equals(req.getMethod()) && !req.getRequestURI().startsWith(req.getContextPath() + "/api/")) {
            String sent = req.getParameter("_csrf");
            if (sent == null || !MessageDigest.isEqual(tok.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(403, "Invalid CSRF token");
                return;
            }
        }
        chain.doFilter(rq, rs);
    }
}
