package et.edu.aau.hotel.auth;
public final class Errors {
    private Errors() { }
    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }
    public static class BadLogin extends RuntimeException {
        public BadLogin() { super("Wrong email or password"); }
    }
    public static class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }
}