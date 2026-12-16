package com.labtrack.filter;

import com.labtrack.model.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebFilter("/app/*")
public class RoleFilter implements Filter {
    private static final Map<String, Set<Role>> RULES = new LinkedHashMap<>();
    static {
        RULES.put("/app/admin", EnumSet.of(Role.ADMIN));
        RULES.put("/app/approve", EnumSet.of(Role.APPROVER, Role.ADMIN));
        RULES.put("/app/review", EnumSet.of(Role.REVIEWER, Role.ADMIN));
        RULES.put("/app/audit", EnumSet.of(Role.REVIEWER, Role.APPROVER, Role.ADMIN));
        RULES.put("/app/reauth", EnumSet.of(Role.APPROVER, Role.ADMIN));
    }

    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("user");
        if (u == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        for (Map.Entry<String, Set<Role>> e : RULES.entrySet()) {
            String p = e.getKey();
            if ((path.equals(p) || path.startsWith(p + "/")) && !e.getValue().contains(u.getRole())) {
                res.sendError(403, "Forbidden");
                return;
            }
        }
        chain.doFilter(rq, rs);
    }
}

