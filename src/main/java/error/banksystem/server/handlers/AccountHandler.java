package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.database.DBConnection;
import error.banksystem.server.HttpUtil;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.security.SecureRandom;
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
 * Handles /api/accounts endpoints.
 */
public class AccountHandler implements HttpHandler {

    private static final Set<String> ACCOUNT_TYPES = Set.of(
            "SAVINGS",
            "CHECKING",
            "MONEY_MARKET",
            "CERTIFICATE_OF_DEPOSIT"
    );

    private final SessionManager sessionManager;
    private final SecureRandom random = new SecureRandom();

    public AccountHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class CreateAccountBody {
        String accountType;
        Long userId;
    }

    static class AmountBody {
        String accountNumber;
        double amount;
    }

    static class TransferBody {
        String fromAccount;
        String toAccount;
        double amount;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/api/accounts".equals(path)) {
                if (method.equalsIgnoreCase("GET")) {
                    handleList(exchange);
                } else if (method.equalsIgnoreCase("POST")) {
                    handleCreate(exchange);
                } else {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if ("/api/accounts/deposit".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleDeposit(exchange);
                return;
            }

            if ("/api/accounts/withdraw".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleWithdraw(exchange);
                return;
            }

            if ("/api/accounts/transfer".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleTransfer(exchange);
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
                ? "SELECT id, account_number, balance, account_type, user_id, created_at FROM accounts WHERE user_id = ? ORDER BY id DESC"
                : "SELECT a.id, a.account_number, a.balance, a.account_type, a.user_id, u.username AS owner_username, a.created_at "
                        + "FROM accounts a JOIN users u ON u.id = a.user_id ORDER BY a.id DESC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            if (isCustomer) {
                ps.setLong(1, session.userId());
            }
            List<Map<String, Object>> accounts = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("accountNumber", rs.getString("account_number"));
                    row.put("balance", rs.getDouble("balance"));
                    row.put("accountType", rs.getString("account_type"));
                    row.put("userId", rs.getLong("user_id"));
                    if (!isCustomer) {
                        row.put("ownerUsername", rs.getString("owner_username"));
                    }
                    Timestamp ts = rs.getTimestamp("created_at");
                    row.put("createdAt", ts != null ? ts.toInstant().toString() : null);
                    accounts.add(row);
                }
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("accounts", accounts);
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to load accounts.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(
                exchange, sessionManager, "USER", "BANK_EMPLOYEE", "SYSTEM_ADMIN"
        );
        if (session == null) {
            return;
        }

        CreateAccountBody body = HttpUtil.readJson(exchange, CreateAccountBody.class);
        if (body == null || body.accountType == null) {
            HttpUtil.sendError(exchange, 400, "Account type is required.");
            return;
        }

        String accountType = body.accountType.trim().toUpperCase();
        if (!ACCOUNT_TYPES.contains(accountType)) {
            HttpUtil.sendError(exchange, 400, "Invalid account type.");
            return;
        }

        long targetUserId = "USER".equals(session.role()) || body.userId == null
                ? session.userId()
                : body.userId;
        if (targetUserId <= 0) {
            HttpUtil.sendError(exchange, 400, "Invalid user ID.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (targetUserId != session.userId()) {
                try (PreparedStatement checkUser = con.prepareStatement("SELECT id FROM users WHERE id = ?")) {
                    checkUser.setLong(1, targetUserId);
                    try (ResultSet rs = checkUser.executeQuery()) {
                        if (!rs.next()) {
                            HttpUtil.sendError(exchange, 404, "Target user not found.");
                            return;
                        }
                    }
                }
            }

            String accountNumber = generateAccountNumber();
            String sql = "INSERT INTO accounts (account_number, balance, user_id, account_type) VALUES (?, 0, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, accountNumber);
                ps.setLong(2, targetUserId);
                ps.setString(3, accountType);
                ps.executeUpdate();

                long newId = 0;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newId = keys.getLong(1);
                    }
                }

                Map<String, Object> account = new LinkedHashMap<>();
                account.put("id", newId);
                account.put("accountNumber", accountNumber);
                account.put("balance", 0.0);
                account.put("userId", targetUserId);
                account.put("accountType", accountType);

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Account created successfully.");
                payload.put("account", account);
                HttpUtil.sendJson(exchange, 201, payload);
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to create account.");
        }
    }

    private void handleDeposit(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        AmountBody body = HttpUtil.readJson(exchange, AmountBody.class);
        if (body == null || body.accountNumber == null || body.accountNumber.trim().isEmpty()) {
            HttpUtil.sendError(exchange, 400, "Account number is required.");
            return;
        }
        if (!Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Deposit amount must be greater than zero.");
            return;
        }

        String accountNumber = body.accountNumber.trim();
        double amount = roundMoney(body.amount);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Double currentBalance = lockOwnedAccountBalance(con, accountNumber, session.userId());
                if (currentBalance == null) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 404, "Account not found.");
                    return;
                }

                try (PreparedStatement upd = con.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_number = ? AND user_id = ?")) {
                    upd.setDouble(1, amount);
                    upd.setString(2, accountNumber);
                    upd.setLong(3, session.userId());
                    upd.executeUpdate();
                }

                recordTransaction(con, null, accountNumber, amount, "DEPOSIT");
                double newBalance = roundMoney(currentBalance + amount);
                con.commit();

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Deposit successful.");
                payload.put("balance", newBalance);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Deposit failed.");
        }
    }

    private void handleWithdraw(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        AmountBody body = HttpUtil.readJson(exchange, AmountBody.class);
        if (body == null || body.accountNumber == null || body.accountNumber.trim().isEmpty()) {
            HttpUtil.sendError(exchange, 400, "Account number is required.");
            return;
        }
        if (!Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Withdrawal amount must be greater than zero.");
            return;
        }

        String accountNumber = body.accountNumber.trim();
        double amount = roundMoney(body.amount);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Double currentBalance = lockOwnedAccountBalance(con, accountNumber, session.userId());
                if (currentBalance == null) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 404, "Account not found.");
                    return;
                }
                if (currentBalance < amount) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 400, "Insufficient funds.");
                    return;
                }

                try (PreparedStatement upd = con.prepareStatement(
                        "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND user_id = ?")) {
                    upd.setDouble(1, amount);
                    upd.setString(2, accountNumber);
                    upd.setLong(3, session.userId());
                    upd.executeUpdate();
                }

                recordTransaction(con, accountNumber, null, amount, "WITHDRAW");
                double newBalance = roundMoney(currentBalance - amount);
                con.commit();

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Withdrawal successful.");
                payload.put("balance", newBalance);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Withdrawal failed.");
        }
    }

    private void handleTransfer(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        TransferBody body = HttpUtil.readJson(exchange, TransferBody.class);
        if (body == null
                || body.fromAccount == null || body.fromAccount.trim().isEmpty()
                || body.toAccount == null || body.toAccount.trim().isEmpty()) {
            HttpUtil.sendError(exchange, 400, "Source and destination account numbers are required.");
            return;
        }

        String fromAccount = body.fromAccount.trim();
        String toAccount = body.toAccount.trim();
        if (fromAccount.equals(toAccount)) {
            HttpUtil.sendError(exchange, 400, "Source and destination accounts cannot be the same.");
            return;
        }
        if (!Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Transfer amount must be greater than zero.");
            return;
        }

        double amount = roundMoney(body.amount);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Double currentBalance = lockOwnedAccountBalance(con, fromAccount, session.userId());
                if (currentBalance == null) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 404, "Source account not found.");
                    return;
                }
                if (currentBalance < amount) {
                    con.rollback();
                    HttpUtil.sendError(exchange, 400, "Insufficient funds.");
                    return;
                }

                try (PreparedStatement destCheck = con.prepareStatement(
                        "SELECT id FROM accounts WHERE account_number = ? FOR UPDATE")) {
                    destCheck.setString(1, toAccount);
                    try (ResultSet rs = destCheck.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            HttpUtil.sendError(exchange, 404, "Destination account not found.");
                            return;
                        }
                    }
                }

                try (PreparedStatement debit = con.prepareStatement(
                        "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND user_id = ?")) {
                    debit.setDouble(1, amount);
                    debit.setString(2, fromAccount);
                    debit.setLong(3, session.userId());
                    debit.executeUpdate();
                }

                try (PreparedStatement credit = con.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_number = ?")) {
                    credit.setDouble(1, amount);
                    credit.setString(2, toAccount);
                    credit.executeUpdate();
                }

                recordTransaction(con, fromAccount, toAccount, amount, "TRANSFER");
                double newBalance = roundMoney(currentBalance - amount);
                con.commit();

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Transfer successful.");
                payload.put("balance", newBalance);
                HttpUtil.sendJson(exchange, 200, payload);
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Transfer failed.");
        }
    }

    private Double lockOwnedAccountBalance(Connection con, String accountNumber, long userId) throws Exception {
        String sql = "SELECT balance FROM accounts WHERE account_number = ? AND user_id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getDouble("balance");
            }
        }
    }

    private void recordTransaction(
            Connection con,
            String fromAccount,
            String toAccount,
            double amount,
            String type) throws Exception {
        String sql = "INSERT INTO transactions (from_account_number, to_account_number, amount, transaction_type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fromAccount);
            ps.setString(2, toAccount);
            ps.setDouble(3, amount);
            ps.setString(4, type);
            ps.executeUpdate();
        }
    }

    private String generateAccountNumber() {
        StringBuilder sb = new StringBuilder("ACC");
        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
