package com.labtrack.filter;

import com.labtrack.model.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.*;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FilterTest {
    HttpServletRequest req = mock(HttpServletRequest.class);
    HttpServletResponse res = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    HttpSession s = mock(HttpSession.class);

    void roleRequest(Role role, String path) {
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn(path);
        if (role == null) { when(req.getSession(false)).thenReturn(null); return; }
        User u = new User(); u.setRole(role);
        when(req.getSession(false)).thenReturn(s);
        when(s.getAttribute("user")).thenReturn(u);
    }

    @Test void analystDeniedOnAdminPath() throws Exception {
        roleRequest(Role.ANALYST, "/app/admin/users");
        new RoleFilter().doFilter(req, res, chain);
        verify(res).sendError(eq(403), anyString());
        verify(chain, never()).doFilter(req, res);
    }
    @Test void adminAllowedOnAdminPath() throws Exception {
        roleRequest(Role.ADMIN, "/app/admin/users");
        new RoleFilter().doFilter(req, res, chain);
        verify(chain).doFilter(req, res);
    }
    @Test void analystAllowedOnHome() throws Exception {
        roleRequest(Role.ANALYST, "/app/home");
        new RoleFilter().doFilter(req, res, chain);
        verify(chain).doFilter(req, res);
    }
    @Test void anonymousRedirectedToLogin() throws Exception {
        roleRequest(null, "/app/home");
        new RoleFilter().doFilter(req, res, chain);
        verify(res).sendRedirect("/login");
    }

    void csrfRequest(String sentToken) {
        when(req.getMethod()).thenReturn("POST");
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/login");
        when(req.getSession(true)).thenReturn(s);
        when(s.getAttribute("csrf")).thenReturn("tok");
        when(req.getParameter("_csrf")).thenReturn(sentToken);
    }

    @Test void csrfBlocksPostWithoutToken() throws Exception {
        csrfRequest(null);
        new CsrfFilter().doFilter(req, res, chain);
        verify(res).sendError(eq(403), anyString());
        verify(chain, never()).doFilter(req, res);
    }
    @Test void csrfAllowsPostWithValidToken() throws Exception {
        csrfRequest("tok");
        new CsrfFilter().doFilter(req, res, chain);
        verify(chain).doFilter(req, res);
    }
}
