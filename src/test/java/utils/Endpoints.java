package utils;

public final class Endpoints {
    private static final String API_PREFIX = "/api/v1";

    private Endpoints() {}

    public static String booksBase() {
        return resource("Books");
    }

    public static String authorsBase() {
        return resource("Authors");
    }

    private static String resource(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Resource name must not be blank");
        }
        String normalized = name.startsWith("/") ? name.substring(1) : name;
        return API_PREFIX + "/" + normalized;
    }
}
