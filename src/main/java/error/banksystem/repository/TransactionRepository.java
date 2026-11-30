/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.repository;

import error.banksystem.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionRepository {

    public void recordDeposit(
            String accountNumber,
            double amount) {

        String sql = """
                INSERT INTO transactions
                (from_account_number,
                 to_account_number,
                 amount,
                 transaction_type)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(1, null);
            ps.setString(2, accountNumber);
            ps.setDouble(3, amount);
            ps.setString(4, "DEPOSIT");

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void recordWithdraw(
            String accountNumber,
            double amount) {

        String sql = """
                INSERT INTO transactions
                (from_account_number,
                 to_account_number,
                 amount,
                 transaction_type)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(1, accountNumber);
            ps.setString(2, null);
            ps.setDouble(3, amount);
            ps.setString(4, "WITHDRAW");

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void recordTransfer(
            String fromAccount,
            String toAccount,
            double amount) {

        String sql = """
                INSERT INTO transactions
                (from_account_number,
                 to_account_number,
                 amount,
                 transaction_type)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(1, fromAccount);
            ps.setString(2, toAccount);
            ps.setDouble(3, amount);
            ps.setString(4, "TRANSFER");

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewAllTransactions() {

        String sql =
                "SELECT * FROM transactions";

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql);

                ResultSet rs =
                        ps.executeQuery()
        ) {

            System.out.println(
                    "\n===== TRANSACTIONS ====="
            );

            while (rs.next()) {

                System.out.println(
                        rs.getLong("id")
                        + " | "
                        + rs.getString(
                                "transaction_type")
                        + " | "
                        + rs.getDouble("amount")
                        + " | "
                        + rs.getString(
                                "from_account_number")
                        + " -> "
                        + rs.getString(
                                "to_account_number")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
