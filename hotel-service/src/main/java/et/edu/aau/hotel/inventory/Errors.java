package et.edu.aau.hotel.inventory;
public final class Errors {
    private Errors() { }
    public static class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }
    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }
}
