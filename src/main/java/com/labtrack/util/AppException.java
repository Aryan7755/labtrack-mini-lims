package com.labtrack.util;

public class AppException extends RuntimeException {
    public AppException(String m) { super(m); }
    public static class Validation extends AppException { public Validation(String m) { super(m); } }
    public static class NotFound extends AppException { public NotFound(String m) { super(m); } }
    public static class Forbidden extends AppException { public Forbidden(String m) { super(m); } }
}
