/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.repository;

import error.banksystem.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoanRepository {
    public void viewLoansByUser(long borrowerId) {

    String sql =
            "SELECT * FROM loans WHERE borrower_id=?";

    try (
            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
    ) {

        ps.setLong(1, borrowerId);

        ResultSet rs =
                ps.executeQuery();

        System.out.println(
                "\n===== MY LOANS ====="
        );

        while (rs.next()) {

            System.out.println(
                    "Loan ID: "
                    + rs.getLong("id")
                    + " | Amount: "
                    + rs.getDouble("amount")
                    + " | Months: "
                    + rs.getInt("repayment_months")
                    + " | Status: "
                    + rs.getString("loan_status")
            );
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    public void requestLoan(
        long borrowerId,
        double amount,
        int repaymentMonths) {

    String sql = """
            INSERT INTO loans
            (borrower_id,
             amount,
             repayment_months,
             loan_status,
             created_date)
            VALUES (?, ?, ?, ?, CURDATE())
            """;

    try (
            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
    ) {

        ps.setLong(1, borrowerId);
        ps.setDouble(2, amount);
        ps.setInt(3, repaymentMonths);
        ps.setString(4, "PENDING");

        ps.executeUpdate();

        System.out.println(
                "Loan Request Submitted Successfully."
        );

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    public void viewAllLoans() {

        String sql = "SELECT * FROM loans";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== LOANS =====");

            while (rs.next()) {

                System.out.println(
                        "ID: " + rs.getLong("id")
                        + " | Borrower ID: "
                        + rs.getLong("borrower_id")
                        + " | Amount: "
                        + rs.getDouble("amount")
                        + " | Status: "
                        + rs.getString("loan_status")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void approveLoan(long loanId) {

        String sql = """
                UPDATE loans
                SET loan_status='APPROVED'
                WHERE id=?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, loanId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Loan Approved Successfully."
                );

            } else {

                System.out.println(
                        "Loan Not Found."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rejectLoan(long loanId) {

        String sql = """
                UPDATE loans
                SET loan_status='REJECTED'
                WHERE id=?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, loanId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Loan Rejected Successfully."
                );

            } else {

                System.out.println(
                        "Loan Not Found."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}