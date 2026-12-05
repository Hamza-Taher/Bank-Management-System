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
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Handles /api/requests endpoints.
 */
public class RequestHandler implements HttpHandler {

    private static final Set<String> REQUEST_TYPES = Set.of(
            "ACCOUNT_OPENING",
            "ACCOUNT_CLOSING",
            "LOAN_REQUEST",
            "WALLET_REQUEST"
    );

    private final SessionManager sessionManager;

    public RequestHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class CreateRequestBody {
        String requestType;
        String description;
    }

    static class RequestActionBody {
        long requestId;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/api/requests".equals(path)) {
                if (method.equalsIgnoreCase("GET")) {
                    handleList(exchange);
                } else if (method.equalsIgnoreCase("POST")) {
                    handleCreate(exchange);
                } else {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if ("/api/requests/approve".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleDecision(exchange, "APPROVED");
                return;
            }

            if ("/api/requests/reject".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleDecision(exchange, "REJECTED");
                return;
            }

            HttpUtil.sendError(exchange, 404, "Endpoint not found.");
        }
    }

    private void handleList(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(
                exchange, sessionManager, "USER", "BANK_EMPLOYEE", "SYSTEM_ADMIN"
        );
        if (session == null) {
            return;
        }

        boolean isCustomer = "USER".equals(session.role());
        String sql = isCustomer
                ? "SELECT id, user_id, request_type, request_status, description, created_at FROM bank_requests "
                        + "WHERE user_id = ? ORDER BY created_at DESC, id DESC"
                : "SELECT r.id, r.user_id, u.username, r.request_type, r.request_status, r.description, r.created_at "
                        + "FROM bank_requests r JOIN users u ON u.id = r.user_id ORDER BY r.created_at DESC, r.id DESC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            if (isCustomer) {
                ps.setLong(1, session.userId());
            }
            List<Map<String, Object>> requests = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("userId", rs.getLong("user_id"));
                    if (!isCustomer) {
                        row.put("username", rs.getString("username"));
                    }
                    row.put("requestType", rs.getString("request_type"));
                    row.put("requestStatus", rs.getString("request_status"));
                    row.put("description", rs.getString("description"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    row.put("createdAt", ts != null ? ts.toInstant().toString() : null);
                    requests.add(row);
                }
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("requests", requests);
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to load requests.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        CreateRequestBody body = HttpUtil.readJson(exchange, CreateRequestBody.class);
        if (body == null || body.requestType == null || body.description == null) {
            HttpUtil.sendError(exchange, 400, "Request type and description are required.");
            return;
        }

        String requestType = body.requestType.trim().toUpperCase();
        if (!REQUEST_TYPES.contains(requestType)) {
            HttpUtil.sendError(exchange, 400, "Invalid request type.");
            return;
        }

        String description = body.description.trim();
        if (description.isEmpty() || description.length() > 500) {
            HttpUtil.sendError(exchange, 400, "Description must be between 1 and 500 characters.");
            return;
        }

        String sql = "INSERT INTO bank_requests (user_id, request_type, request_status, description) "
                + "VALUES (?, ?, 'PENDING', ?)";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setLong(1, session.userId());
            ps.setString(2, requestType);
            ps.setString(3, description);
            ps.executeUpdate();

            long newId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getLong(1);
                }
            }

            Map<String, Object> req = new LinkedHashMap<>();
            req.put("id", newId);
            req.put("userId", session.userId());
            req.put("requestType", requestType);
            req.put("requestStatus", "PENDING");
            req.put("description", description);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Request submitted successfully.");
            payload.put("request", req);
            HttpUtil.sendJson(exchange, 201, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to submit request.");
        }
    }

    private void handleDecision(HttpExchange exchange, String targetStatus) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "BANK_EMPLOYEE");
        if (session == null) {
            return;
        }

        RequestActionBody body = HttpUtil.readJson(exchange, RequestActionBody.class);
        if (body == null || body.requestId <= 0) {
            HttpUtil.sendError(exchange, 400, "Valid request ID is required.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String currentStatus = null;
            try (PreparedStatement check = con.prepareStatement("SELECT request_status FROM bank_requests WHERE id = ?")) {
                check.setLong(1, body.requestId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        HttpUtil.sendError(exchange, 404, "Request not found.");
                        return;
                    }
                    currentStatus = rs.getString("request_status");
                }
            }

            if (!"PENDING".equalsIgnoreCase(currentStatus)) {
                HttpUtil.sendError(exchange, 409, "Only pending requests can be updated.");
                return;
            }

            String sql = "UPDATE bank_requests SET request_status = ? WHERE id = ? AND request_status = 'PENDING'";
            try (PreparedStatement upd = con.prepareStatement(sql)) {
                upd.setString(1, targetStatus);
                upd.setLong(2, body.requestId);
                int rows = upd.executeUpdate();
                if (rows == 0) {
                    HttpUtil.sendError(exchange, 409, "Request status could not be updated.");
                    return;
                }
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Request " + targetStatus.toLowerCase() + " successfully.");
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to update request status.");
        }
    }
}
