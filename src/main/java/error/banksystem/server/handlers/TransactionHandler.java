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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles GET /api/transactions.
 */
public class TransactionHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public TransactionHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"/api/transactions".equals(exchange.getRequestURI().getPath())) {
                HttpUtil.sendError(exchange, 404, "Endpoint not found.");
                return;
            }
            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                HttpUtil.sendMethodNotAllowed(exchange, "GET");
                return;
            }

            SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager);
            if (session == null) {
                return;
            }

            boolean isCustomer = "USER".equals(session.role());
            String sql = isCustomer
                    ? "SELECT id, from_account_number, to_account_number, amount, transaction_type, created_at "
                            + "FROM transactions "
                            + "WHERE from_account_number IN (SELECT account_number FROM accounts WHERE user_id = ?) "
                            + "OR to_account_number IN (SELECT account_number FROM accounts WHERE user_id = ?) "
                            + "ORDER BY created_at DESC, id DESC"
                    : "SELECT id, from_account_number, to_account_number, amount, transaction_type, created_at "
                            + "FROM transactions ORDER BY created_at DESC, id DESC";

            try (
                    Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(sql)
            ) {
                if (isCustomer) {
                    ps.setLong(1, session.userId());
                    ps.setLong(2, session.userId());
                }
                List<Map<String, Object>> transactions = new ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("id", rs.getLong("id"));
                        row.put("fromAccountNumber", rs.getString("from_account_number"));
                        row.put("toAccountNumber", rs.getString("to_account_number"));
                        row.put("amount", rs.getDouble("amount"));
                        row.put("transactionType", rs.getString("transaction_type"));
                        Timestamp ts = rs.getTimestamp("created_at");
                        row.put("createdAt", ts != null ? ts.toInstant().toString() : null);
                        transactions.add(row);
                    }
                }
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("transactions", transactions);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                e.printStackTrace();
                HttpUtil.sendError(exchange, 500, "Failed to load transactions.");
            }
        }
    }
}
