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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles /api/wallets endpoints.
 */
public class WalletHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public WalletHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class WalletAmountBody {
        long walletId;
        double amount;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/api/wallets".equals(path)) {
                if (method.equalsIgnoreCase("GET")) {
                    handleList(exchange);
                } else if (method.equalsIgnoreCase("POST")) {
                    handleCreate(exchange);
                } else {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if ("/api/wallets/deposit".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleDeposit(exchange);
                return;
            }

            if ("/api/wallets/withdraw".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleWithdraw(exchange);
                return;
            }

            HttpUtil.sendError(exchange, 404, "Endpoint not found.");
        }
    }

    private void handleList(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager);
        if (session == null) {
            return;
        }

        boolean isCustomer = "USER".equals(session.role());
        String sql = isCustomer
                ? "SELECT id, owner_id, balance, status FROM wallets WHERE owner_id = ? ORDER BY id DESC"
                : "SELECT w.id, w.owner_id, u.username AS owner_username, w.balance, w.status "
                        + "FROM wallets w JOIN users u ON u.id = w.owner_id ORDER BY w.id DESC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            if (isCustomer) {
                ps.setLong(1, session.userId());
            }
            List<Map<String, Object>> wallets = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("ownerId", rs.getLong("owner_id"));
                    if (!isCustomer) {
                        row.put("ownerUsername", rs.getString("owner_username"));
                    }
                    row.put("balance", rs.getDouble("balance"));
                    row.put("status", rs.getString("status"));
                    wallets.add(row);
                }
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("wallets", wallets);
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to load wallets.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        String sql = "INSERT INTO wallets (owner_id, balance, status) VALUES (?, 0, 'ACTIVE')";
        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setLong(1, session.userId());
            ps.executeUpdate();

            long newId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getLong(1);
                }
            }

            Map<String, Object> wallet = new LinkedHashMap<>();
            wallet.put("id", newId);
            wallet.put("ownerId", session.userId());
            wallet.put("balance", 0.0);
            wallet.put("status", "ACTIVE");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Wallet created successfully.");
            payload.put("wallet", wallet);
            HttpUtil.sendJson(exchange, 201, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to create wallet.");
        }
    }

    private void handleDeposit(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        WalletAmountBody body = HttpUtil.readJson(exchange, WalletAmountBody.class);
        if (body == null || body.walletId <= 0) {
            HttpUtil.sendError(exchange, 400, "Valid wallet ID is required.");
            return;
        }
        if (!Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Deposit amount must be greater than zero.");
            return;
        }

        double amount = Math.round(body.amount * 100.0) / 100.0;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String checkSql = "SELECT balance, status FROM wallets WHERE id = ? AND owner_id = ? FOR UPDATE";
                double currentBalance;
                String status;
                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setLong(1, body.walletId);
                    check.setLong(2, session.userId());
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            HttpUtil.sendError(exchange, 404, "Wallet not found.");
                            return;
                        }
                        currentBalance = rs.getDouble("balance");
                        status = rs.getString("status");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(status)) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 409, "Wallet is not active (" + status + ").");
                    return;
                }

                try (PreparedStatement upd = con.prepareStatement(
                        "UPDATE wallets SET balance = balance + ? WHERE id = ? AND owner_id = ?")) {
                    upd.setDouble(1, amount);
                    upd.setLong(2, body.walletId);
                    upd.setLong(3, session.userId());
                    upd.executeUpdate();
                }

                double newBalance = Math.round((currentBalance + amount) * 100.0) / 100.0;
                con.commit();

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Wallet deposit successful.");
                payload.put("balance", newBalance);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Wallet deposit failed.");
        }
    }

    private void handleWithdraw(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        WalletAmountBody body = HttpUtil.readJson(exchange, WalletAmountBody.class);
        if (body == null || body.walletId <= 0) {
            HttpUtil.sendError(exchange, 400, "Valid wallet ID is required.");
            return;
        }
        if (!Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Withdrawal amount must be greater than zero.");
            return;
        }

        double amount = Math.round(body.amount * 100.0) / 100.0;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String checkSql = "SELECT balance, status FROM wallets WHERE id = ? AND owner_id = ? FOR UPDATE";
                double currentBalance;
                String status;
                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setLong(1, body.walletId);
                    check.setLong(2, session.userId());
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            HttpUtil.sendError(exchange, 404, "Wallet not found.");
                            return;
                        }
                        currentBalance = rs.getDouble("balance");
                        status = rs.getString("status");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(status)) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 409, "Wallet is not active (" + status + ").");
                    return;
                }
                if (currentBalance < amount) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 400, "Insufficient wallet balance.");
                    return;
                }

                try (PreparedStatement upd = con.prepareStatement(
                        "UPDATE wallets SET balance = balance - ? WHERE id = ? AND owner_id = ?")) {
                    upd.setDouble(1, amount);
                    upd.setLong(2, body.walletId);
                    upd.setLong(3, session.userId());
                    upd.executeUpdate();
                }

                double newBalance = Math.round((currentBalance - amount) * 100.0) / 100.0;
                con.commit();

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Wallet withdrawal successful.");
                payload.put("balance", newBalance);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Wallet withdrawal failed.");
        }
    }
}
