package error.banksystem.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared JSON, cookie, and authorization helpers for HTTP handlers.
 */
public final class HttpUtil {

    public static final Gson GSON = new Gson();
    private static final int MAX_BODY_BYTES = 64 * 1024;

    private HttpUtil() {
    }

    public static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        headers.set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    public static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", false);
        payload.put("message", message);
        sendJson(exchange, status, payload);
    }

    public static void sendMethodNotAllowed(HttpExchange exchange, String allowed) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowed);
        sendError(exchange, 405, "Method not allowed.");
    }

    public static <T> T readJson(HttpExchange exchange, Class<T> type) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            byte[] raw = in.readNBytes(MAX_BODY_BYTES + 1);
            if (raw.length > MAX_BODY_BYTES) {
                return null;
            }
            String text = new String(raw, StandardCharsets.UTF_8).trim();
            if (text.isEmpty()) {
                return null;
            }
            return GSON.fromJson(text, type);
        } catch (JsonSyntaxException e) {
            return null;
        }
    }

    public static String extractCookie(HttpExchange exchange, String name) {
        List<String> cookieHeaders = exchange.getRequestHeaders().get("Cookie");
        if (cookieHeaders == null) {
            return null;
        }
        for (String header : cookieHeaders) {
            if (header == null) {
                continue;
            }
            String[] parts = header.split(";");
            for (String part : parts) {
                int eq = part.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = part.substring(0, eq).trim();
                if (key.equals(name)) {
                    return part.substring(eq + 1).trim();
                }
            }
        }
        return null;
    }

    public static void setSessionCookie(HttpExchange exchange, String token) {
        long maxAge = SessionManager.SESSION_TTL.toSeconds();
        String cookie = SessionManager.COOKIE_NAME + "=" + token
                + "; HttpOnly; SameSite=Strict; Path=/; Max-Age=" + maxAge;
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
    }

    public static void clearSessionCookie(HttpExchange exchange) {
        String cookie = SessionManager.COOKIE_NAME + "=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0";
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
    }

    public static SessionManager.Session requireAuth(
            HttpExchange exchange,
            SessionManager sessionManager,
            String... allowedRoles) throws IOException {

        String token = extractCookie(exchange, SessionManager.COOKIE_NAME);
        SessionManager.Session session = sessionManager.get(token);
        if (session == null) {
            clearSessionCookie(exchange);
            sendError(exchange, 401, "Authentication required.");
            return null;
        }
        if (allowedRoles != null && allowedRoles.length > 0) {
            boolean allowed = Arrays.asList(allowedRoles).contains(session.role());
            if (!allowed) {
                sendError(exchange, 403, "You do not have permission to perform this action.");
                return null;
            }
        }
        return session;
    }
}
