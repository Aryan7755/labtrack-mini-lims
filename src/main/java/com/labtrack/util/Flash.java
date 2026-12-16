package com.labtrack.util;

import jakarta.servlet.http.*;

public final class Flash {
    public static void ok(HttpServletRequest r, String m) { r.getSession().setAttribute("flashOk", m); }
    public static void error(HttpServletRequest r, String m) { r.getSession().setAttribute("flashError", m); }
    public static void pull(HttpServletRequest r) {
        HttpSession s = r.getSession();
        for (String k : new String[]{"flashOk", "flashError"}) {
            Object v = s.getAttribute(k);
            if (v != null) { r.setAttribute(k, v); s.removeAttribute(k); }
        }
    }
    private Flash() {}
}
