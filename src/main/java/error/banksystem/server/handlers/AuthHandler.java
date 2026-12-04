package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.server.HttpUtil;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles POST /logout and GET /api/me.
 */
public class AuthHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public AuthHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/logout".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                String token = HttpUtil.extractCookie(exchange, SessionManager.COOKIE_NAME);
                sessionManager.invalidate(token);
                HttpUtil.clearSessionCookie(exchange);
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                HttpUtil.sendJson(exchange, 200, payload);
                return;
            }

            if ("/api/me".equals(path)) {
                if (!method.equalsIgnoreCase("GET")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET");
                    return;
                }
                SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager);
                if (session == null) {
                    return;
                }
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("userId", session.userId());
                payload.put("username", session.username());
                payload.put("role", session.role());
                HttpUtil.sendJson(exchange, 200, payload);
                return;
            }

            HttpUtil.sendError(exchange, 404, "Not found.");
        }
    }
}
