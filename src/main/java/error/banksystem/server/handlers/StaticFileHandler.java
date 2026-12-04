package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Read-only handler that serves the bundled web frontend from the
 * classpath folder "frontend/".
 *
 * Only GET/HEAD are allowed, only a fixed set of file extensions is
 * served, and request paths are restricted to a safe character set so
 * nothing outside "frontend/" can be reached.
 */
public class StaticFileHandler implements HttpHandler {

    private static final String ROOT = "frontend";

    /** Letters, digits, "-", "_", "." and "/" only; no "..", no "//". */
    private static final Pattern SAFE_PATH =
            Pattern.compile("^/(?:[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9]+)?/)*[A-Za-z0-9_-]+\\.[A-Za-z0-9]+$");

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "svg", "image/svg+xml",
            "png", "image/png",
            "ico", "image/x-icon"
    );

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try (exchange) {

            String method = exchange.getRequestMethod();
            boolean head = method.equalsIgnoreCase("HEAD");

            if (!method.equalsIgnoreCase("GET") && !head) {
                exchange.getResponseHeaders().add("Allow", "GET, HEAD");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();

            // The login page lives at /login; send the site root there.
            if (path == null || path.equals("/")) {
                exchange.getResponseHeaders().add("Location", "/login");
                exchange.sendResponseHeaders(302, -1);
                return;
            }

            if (!SAFE_PATH.matcher(path).matches()) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            String extension = path.substring(path.lastIndexOf('.') + 1).toLowerCase();
            String contentType = CONTENT_TYPES.get(extension);

            if (contentType == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            byte[] bytes;

            try (InputStream in = getClass()
                    .getClassLoader()
                    .getResourceAsStream(ROOT + path)) {

                if (in == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }

                bytes = in.readAllBytes();
            }

            addSecurityHeaders(exchange, contentType);

            if (head) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            exchange.sendResponseHeaders(200, bytes.length == 0 ? -1 : bytes.length);

            if (bytes.length > 0) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            }
        }
    }

    /**
     * Shared hardening headers for frontend responses.
     */
    public static void addSecurityHeaders(HttpExchange exchange, String contentType) {

        var headers = exchange.getResponseHeaders();

        headers.set("Content-Type", contentType);
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        headers.set("Referrer-Policy", "no-referrer");
        headers.set("Cache-Control", "no-store");
        headers.set(
                "Content-Security-Policy",
                "default-src 'self'; script-src 'self'; style-src 'self'; "
                        + "img-src 'self' data:; connect-src 'self'; "
                        + "base-uri 'none'; form-action 'self'; frame-ancestors 'none'"
        );
    }
}
