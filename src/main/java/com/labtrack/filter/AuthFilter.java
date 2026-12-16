package com.labtrack.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter("/app/*")
public class AuthFilter implements Filter {
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("user") == null) {
            ((HttpServletResponse) rs).sendRedirect(req.getContextPath() + "/login");
            return;
        }
        chain.doFilter(rq, rs);
    }
}
