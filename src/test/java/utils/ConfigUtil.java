package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigUtil {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = ConfigUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static String getBaseUrl() {
        String env = System.getenv("BASE_URL");
        if (env != null && !env.isBlank()) return env.trim();
        String sys = System.getProperty("baseUrl");
        if (sys != null && !sys.isBlank()) return sys.trim();
        String file = props.getProperty("baseUrl");
        if (file == null || file.isBlank()) {
            throw new IllegalStateException("Base URL is not configured. Set env BASE_URL or property baseUrl.");
        }
        return file.trim();
    }
}
