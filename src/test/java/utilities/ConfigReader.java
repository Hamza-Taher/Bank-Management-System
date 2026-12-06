package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Reads src/test/resources/config.properties.
 *
 * A value given on the command line always wins over the file, and an
 * environment variable with the same name in upper case is used as a last
 * resort. That is what makes the same suite runnable on the laptop, on another
 * browser, and on a CI machine without touching the code:
 *
 *   mvn test -Dbrowser=firefox -Dheadless=true
 *   mvn test -Dapp.url=http://localhost:8080/
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                PROPERTIES.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("config.properties could not be read", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        return get(key, null);
    }

    public static String get(String key, String defaultValue) {
        String system = System.getProperty(key);
        if (system != null && !system.trim().isEmpty()) {
            return system.trim();
        }
        String environment = System.getenv(key.toUpperCase().replace('.', '_'));
        if (environment != null && !environment.trim().isEmpty()) {
            return environment.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        return defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static String browser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static int timeoutSeconds() {
        return getInt("timeout.seconds", 10);
    }

    public static boolean headless() {
        return getBoolean("headless", false);
    }

    public static String screenshotDir() {
        return get("screenshot.dir", "target/screenshots");
    }

    /** The application under test: frontend-Bank/index.html unless app.url is set. */
    public static String appUrl() {
        String configured = get("app.url");
        if (configured != null) {
            return configured;
        }
        return existingFile("frontend-Bank/index.html");
    }

    /** Any page that ships inside src/main/resources, given as a path below it. */
    public static String resourceUrl(String pathUnderMainResources) {
        return existingFile("src/main/resources/" + pathUnderMainResources);
    }

    private static String existingFile(String relativePath) {
        Path path = Paths.get(relativePath).toAbsolutePath();
        if (!Files.exists(path)) {
            throw new IllegalStateException(
                    relativePath + " was not found at " + path
                            + ". Run Maven from the project root, or pass -Dapp.url=...");
        }
        return path.toUri().toString();
    }
}
