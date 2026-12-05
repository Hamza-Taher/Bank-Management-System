package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.database.DBConnection;
import error.banksystem.server.HttpUtil;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class LoginHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public LoginHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class LoginRequest {
        String username;
        String password;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestMethod();

            if (method.equalsIgnoreCase("GET")) {
                serveLoginPage(exchange);
                return;
            }

            if (!method.equalsIgnoreCase("POST")) {
                HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                return;
            }

            LoginRequest request = HttpUtil.readJson(exchange, LoginRequest.class);
            if (request == null || request.username == null || request.password == null) {
                HttpUtil.sendError(exchange, 400, "Username and password are required.");
                return;
            }

            String username = request.username.trim();
            String password = request.password;
            if (username.isEmpty() || password.isEmpty()) {
                HttpUtil.sendError(exchange, 400, "Username and password are required.");
                return;
            }

            String sql = "SELECT id, username, password, role FROM users WHERE username = ?";

            try (
                    Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(sql)
            ) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getString("password").equals(password)) {
                        HttpUtil.sendError(exchange, 401, "Invalid username or password");
                        return;
                    }

                    long userId = rs.getLong("id");
                    String dbUsername = rs.getString("username");
                    String role = rs.getString("role");

                    String token = sessionManager.create(userId, dbUsername, role);
                    HttpUtil.setSessionCookie(exchange, token);

                    Map<String, Object> payload = new LinkedHashMap<>();
                    payload.put("success", true);
                    payload.put("userId", userId);
                    payload.put("username", dbUsername);
                    payload.put("role", role);
                    HttpUtil.sendJson(exchange, 200, payload);
                }
            } catch (Exception e) {
                e.printStackTrace();
                HttpUtil.sendError(exchange, 500, "Server Error");
            }
        }
    }

    private void serveLoginPage(HttpExchange exchange) throws IOException {
        byte[] bytes;
        try (InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream("frontend/login.html")) {
            if (inputStream == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            bytes = inputStream.readAllBytes();
        }

        StaticFileHandler.addSecurityHeaders(exchange, "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
