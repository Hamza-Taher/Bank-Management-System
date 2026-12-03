package error.banksystem.repository;

import error.banksystem.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AccountRepository {

    private final TransactionRepository transactionRepository =
            new TransactionRepository();

    public void viewAllAccounts() {

        String sql = "SELECT * FROM accounts";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== ACCOUNTS =====");

            while (rs.next()) {

                System.out.println(
                        "ID: " + rs.getLong("id")
                        + " | Account Number: "
                        + rs.getString("account_number")
                        + " | Balance: "
                        + rs.getDouble("balance")
                        + " | Type: "
                        + rs.getString("account_type")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void viewAccountsByUser(
        long userId) {

    String sql =
            "SELECT * FROM accounts WHERE user_id=?";

    try (
            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
    ) {

        ps.setLong(1, userId);

        ResultSet rs =
                ps.executeQuery();

        System.out.println(
                "\n===== MY ACCOUNTS ====="
        );

        while (rs.next()) {

            System.out.println(
                    "ID: "
                    + rs.getLong("id")
                    + " | Account Number: "
                    + rs.getString("account_number")
                    + " | Balance: "
                    + rs.getDouble("balance")
                    + " | Type: "
                    + rs.getString("account_type")
            );
        }

    } catch (Exception e) {

        e.printStackTrace();

    }
}
    public void deposit(String accountNumber,
                        double amount) {

        String sql = """
                UPDATE accounts
                SET balance = balance + ?
                WHERE account_number = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                transactionRepository.recordDeposit(
                        accountNumber,
                        amount
                );

                System.out.println(
                        "Deposit Successful."
                );

            } else {

                System.out.println(
                        "Account Not Found."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void withdraw(String accountNumber,
                         double amount) {

        String checkSql =
                "SELECT balance FROM accounts WHERE account_number=?";

        String updateSql = """
                UPDATE accounts
                SET balance = balance - ?
                WHERE account_number = ?
                """;

        try (
                Connection con = DBConnection.getConnection()
        ) {

            PreparedStatement checkStmt =
                    con.prepareStatement(checkSql);

            checkStmt.setString(1, accountNumber);

            ResultSet rs =
                    checkStmt.executeQuery();

            if (!rs.next()) {

                System.out.println(
                        "Account Not Found."
                );

                return;
            }

            double currentBalance =
                    rs.getDouble("balance");

            if (currentBalance < amount) {

                System.out.println(
                        "Insufficient Funds."
                );

                return;
            }

            PreparedStatement updateStmt =
                    con.prepareStatement(updateSql);

            updateStmt.setDouble(1, amount);
            updateStmt.setString(2, accountNumber);

            updateStmt.executeUpdate();

            transactionRepository.recordWithdraw(
                    accountNumber,
                    amount
            );

            System.out.println(
                    "Withdraw Successful."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
  
    
    public void transfer(String fromAccount,
                         String toAccount,
                         double amount) {

        String checkSql =
                "SELECT balance FROM accounts WHERE account_number=?";

        String withdrawSql = """
                UPDATE accounts
                SET balance = balance - ?
                WHERE account_number = ?
                """;

        String depositSql = """
                UPDATE accounts
                SET balance = balance + ?
                WHERE account_number = ?
                """;

        try (
                Connection con = DBConnection.getConnection()
        ) {

            con.setAutoCommit(false);

            PreparedStatement checkStmt =
                    con.prepareStatement(checkSql);

            checkStmt.setString(1, fromAccount);

            ResultSet rs =
                    checkStmt.executeQuery();

            if (!rs.next()) {

                System.out.println(
                        "Source Account Not Found."
                );

                return;
            }

            double balance =
                    rs.getDouble("balance");

            if (balance < amount) {

                System.out.println(
                        "Insufficient Funds."
                );

                return;
            }

            PreparedStatement withdrawStmt =
                    con.prepareStatement(withdrawSql);

            withdrawStmt.setDouble(1, amount);
            withdrawStmt.setString(2, fromAccount);

            withdrawStmt.executeUpdate();

            PreparedStatement depositStmt =
                    con.prepareStatement(depositSql);

            depositStmt.setDouble(1, amount);
            depositStmt.setString(2, toAccount);

            int destinationRows =
                    depositStmt.executeUpdate();

            if (destinationRows == 0) {

                con.rollback();

                System.out.println(
                        "Destination Account Not Found."
                );

                return;
            }

            con.commit();

            transactionRepository.recordTransfer(
                    fromAccount,
                    toAccount,
                    amount
            );

            System.out.println(
                    "Transfer Successful."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}