package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.database.DBConnection;
import error.banksystem.server.HttpUtil;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Handles /api/users endpoints. Never returns password values.
 */
public class UserHandler implements HttpHandler {

    private static final Set<String> VALID_ROLES = Set.of(
            "USER",
            "BANK_EMPLOYEE",
            "BANK_MANAGER",
            "SYSTEM_ADMIN"
    );

    private final SessionManager sessionManager;

    public UserHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class CreateUserBody {
        String username;
        String email;
        String password;
        String role;
        String phoneNumber;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/api/users".equals(path)) {
                if (method.equalsIgnoreCase("GET")) {
                    handleList(exchange);
                } else if (method.equalsIgnoreCase("POST")) {
                    handleCreate(exchange);
                } else {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if (path.startsWith("/api/users/")) {
                if (!method.equalsIgnoreCase("DELETE")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "DELETE");
                    return;
                }
                String idPart = path.substring("/api/users/".length());
                long targetId;
                try {
                    targetId = Long.parseLong(idPart);
                } catch (NumberFormatException e) {
                    HttpUtil.sendError(exchange, 400, "Invalid user ID.");
                    return;
                }
                handleDelete(exchange, targetId);
                return;
            }

            HttpUtil.sendError(exchange, 404, "Endpoint not found.");
        }
    }

    private void handleList(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(
                exchange, sessionManager, "SYSTEM_ADMIN", "BANK_EMPLOYEE"
        );
        if (session == null) {
            return;
        }

        boolean isAdmin = "SYSTEM_ADMIN".equals(session.role());
        String sql = isAdmin
                ? "SELECT id, username, email, role, phone_number FROM users ORDER BY id ASC"
                : "SELECT id, username, email, role, phone_number FROM users WHERE role = 'USER' ORDER BY id ASC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            List<Map<String, Object>> users = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getLong("id"));
                row.put("username", rs.getString("username"));
                row.put("email", rs.getString("email"));
                row.put("role", rs.getString("role"));
                row.put("phoneNumber", rs.getString("phone_number"));
                users.add(row);
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("users", users);
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to load users.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "SYSTEM_ADMIN");
        if (session == null) {
            return;
        }

        CreateUserBody body = HttpUtil.readJson(exchange, CreateUserBody.class);
        if (body == null
                || isBlank(body.username)
                || isBlank(body.email)
                || isBlank(body.password)
                || isBlank(body.role)) {
            HttpUtil.sendError(exchange, 400, "Username, email, password, and role are required.");
            return;
        }

        String username = body.username.trim();
        String email = body.email.trim();
        String password = body.password;
        String role = body.role.trim().toUpperCase();
        String phone = body.phoneNumber != null ? body.phoneNumber.trim() : "";

        if (username.length() > 50 || email.length() > 100 || password.length() > 255 || phone.length() > 20) {
            HttpUtil.sendError(exchange, 400, "One or more fields exceed the allowed length.");
            return;
        }
        if (!email.contains("@")) {
            HttpUtil.sendError(exchange, 400, "Enter a valid email address.");
            return;
        }
        if (!VALID_ROLES.contains(role)) {
            HttpUtil.sendError(exchange, 400, "Invalid role.");
            return;
        }

        String sql = "INSERT INTO users (username, email, password, role, phone_number) VALUES (?, ?, ?, ?, ?)";
        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setString(5, phone.isEmpty() ? null : phone);
            ps.executeUpdate();

            long newId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getLong(1);
                }
            }

            Map<String, Object> user = new LinkedHashMap<>();
            user.put("id", newId);
            user.put("username", username);
            user.put("email", email);
            user.put("role", role);
            user.put("phoneNumber", phone.isEmpty() ? null : phone);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "User created successfully.");
            payload.put("user", user);
            HttpUtil.sendJson(exchange, 201, payload);
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                HttpUtil.sendError(exchange, 409, "Username or email already exists.");
                return;
            }
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to create user.");
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to create user.");
        }
    }

    private void handleDelete(HttpExchange exchange, long targetId) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "SYSTEM_ADMIN");
        if (session == null) {
            return;
        }

        if (targetId <= 0) {
            HttpUtil.sendError(exchange, 400, "Invalid user ID.");
            return;
        }
        if (targetId == session.userId()) {
            HttpUtil.sendError(exchange, 400, "You cannot delete your own account while signed in.");
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setLong(1, targetId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                HttpUtil.sendError(exchange, 404, "User not found.");
                return;
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "User deleted successfully.");
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                HttpUtil.sendError(exchange, 409, "Cannot delete user because related banking records exist.");
                return;
            }
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to delete user.");
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to delete user.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
