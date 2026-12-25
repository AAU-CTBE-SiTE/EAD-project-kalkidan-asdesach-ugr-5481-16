package et.edu.aau.hotel.booking;
public final class Errors {
    private Errors() { }
    public static class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }
    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }
    public static class Forbidden extends RuntimeException {
        public Forbidden(String message) { super(message); }
    }
    public static class BadRequest extends RuntimeException {
        public BadRequest(String message) { super(message); }
    }
    public static class Unavailable extends RuntimeException {
        public Unavailable(String message) { super(message); }
    }
}