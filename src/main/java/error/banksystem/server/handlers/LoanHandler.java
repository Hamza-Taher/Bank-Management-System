package error.banksystem.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.database.DBConnection;
import error.banksystem.server.HttpUtil;
import error.banksystem.server.auth.SessionManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles /api/loans endpoints.
 */
public class LoanHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public LoanHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    static class CreateLoanBody {
        double amount;
        int repaymentMonths;
    }

    static class LoanActionBody {
        long loanId;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("/api/loans".equals(path)) {
                if (method.equalsIgnoreCase("GET")) {
                    handleList(exchange);
                } else if (method.equalsIgnoreCase("POST")) {
                    handleCreate(exchange);
                } else {
                    HttpUtil.sendMethodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if ("/api/loans/approve".equals(path)) {
                if (!method.equalsIgnoreCase("POST")) {
                    HttpUtil.sendMethodNotAllowed(exchange, "POST");
                    return;
                }
                handleDecision(exchange, "APPROVED");
                return;
            }

            if ("/api/loans/reject".equals(path)) {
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
                exchange, sessionManager, "USER", "BANK_MANAGER", "SYSTEM_ADMIN"
        );
        if (session == null) {
            return;
        }

        boolean isCustomer = "USER".equals(session.role());
        String sql = isCustomer
                ? "SELECT id, borrower_id, amount, repayment_months, loan_status, created_date FROM loans WHERE borrower_id = ? ORDER BY id DESC"
                : "SELECT l.id, l.borrower_id, u.username AS borrower_username, l.amount, l.repayment_months, l.loan_status, l.created_date "
                        + "FROM loans l JOIN users u ON u.id = l.borrower_id ORDER BY l.id DESC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            if (isCustomer) {
                ps.setLong(1, session.userId());
            }
            List<Map<String, Object>> loans = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("borrowerId", rs.getLong("borrower_id"));
                    if (!isCustomer) {
                        row.put("borrowerUsername", rs.getString("borrower_username"));
                    }
                    row.put("amount", rs.getDouble("amount"));
                    row.put("repaymentMonths", rs.getInt("repayment_months"));
                    row.put("loanStatus", rs.getString("loan_status"));
                    Date created = rs.getDate("created_date");
                    row.put("createdDate", created != null ? created.toString() : null);
                    loans.add(row);
                }
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("loans", loans);
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to load loans.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "USER");
        if (session == null) {
            return;
        }

        CreateLoanBody body = HttpUtil.readJson(exchange, CreateLoanBody.class);
        if (body == null || !Double.isFinite(body.amount) || body.amount <= 0) {
            HttpUtil.sendError(exchange, 400, "Loan amount must be greater than zero.");
            return;
        }
        if (body.repaymentMonths < 1 || body.repaymentMonths > 360) {
            HttpUtil.sendError(exchange, 400, "Repayment months must be between 1 and 360.");
            return;
        }

        double amount = Math.round(body.amount * 100.0) / 100.0;
        String sql = "INSERT INTO loans (borrower_id, amount, repayment_months, loan_status, created_date) "
                + "VALUES (?, ?, ?, 'PENDING', CURDATE())";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setLong(1, session.userId());
            ps.setDouble(2, amount);
            ps.setInt(3, body.repaymentMonths);
            ps.executeUpdate();

            long newId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getLong(1);
                }
            }

            Map<String, Object> loan = new LinkedHashMap<>();
            loan.put("id", newId);
            loan.put("borrowerId", session.userId());
            loan.put("amount", amount);
            loan.put("repaymentMonths", body.repaymentMonths);
            loan.put("loanStatus", "PENDING");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Loan request submitted successfully.");
            payload.put("loan", loan);
            HttpUtil.sendJson(exchange, 201, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to submit loan request.");
        }
    }

    private void handleDecision(HttpExchange exchange, String targetStatus) throws IOException {
        SessionManager.Session session = HttpUtil.requireAuth(exchange, sessionManager, "BANK_MANAGER");
        if (session == null) {
            return;
        }

        LoanActionBody body = HttpUtil.readJson(exchange, LoanActionBody.class);
        if (body == null || body.loanId <= 0) {
            HttpUtil.sendError(exchange, 400, "Valid loan ID is required.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String currentStatus = null;
            try (PreparedStatement check = con.prepareStatement("SELECT loan_status FROM loans WHERE id = ?")) {
                check.setLong(1, body.loanId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        HttpUtil.sendError(exchange, 404, "Loan not found.");
                        return;
                    }
                    currentStatus = rs.getString("loan_status");
                }
            }

            if (!"PENDING".equalsIgnoreCase(currentStatus)) {
                HttpUtil.sendError(exchange, 409, "Only pending loans can be updated.");
                return;
            }

            String sql = "UPDATE loans SET loan_status = ? WHERE id = ? AND loan_status = 'PENDING'";
            try (PreparedStatement upd = con.prepareStatement(sql)) {
                upd.setString(1, targetStatus);
                upd.setLong(2, body.loanId);
                int rows = upd.executeUpdate();
                if (rows == 0) {
                    HttpUtil.sendError(exchange, 409, "Loan status could not be updated.");
                    return;
                }
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Loan " + targetStatus.toLowerCase() + " successfully.");
            HttpUtil.sendJson(exchange, 200, payload);
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Failed to update loan status.");
        }
    }
}
