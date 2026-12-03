/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.repository;

import error.banksystem.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class WalletRepository {

    public void viewAllWallets() {

        String sql = "SELECT * FROM wallets";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== WALLETS =====");

            while (rs.next()) {

                System.out.println(
                        "Wallet ID: "
                        + rs.getLong("id")
                        + " | Owner ID: "
                        + rs.getLong("owner_id")
                        + " | Balance: "
                        + rs.getDouble("balance")
                        + " | Status: "
                        + rs.getString("status")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void createWallet(long ownerId) {

        String sql = """
                INSERT INTO wallets
                (owner_id,balance,status)
                VALUES (?,0,'ACTIVE')
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, ownerId);

            ps.executeUpdate();

            System.out.println(
                    "Wallet Created Successfully."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void depositToWallet(
            long walletId,
            double amount) {

        String sql = """
                UPDATE wallets
                SET balance = balance + ?
                WHERE id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setDouble(1, amount);
            ps.setLong(2, walletId);

            ps.executeUpdate();

            System.out.println(
                    "Wallet Deposit Successful."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void withdrawFromWallet(
            long walletId,
            double amount) {

        String checkSql =
                "SELECT balance FROM wallets WHERE id=?";

        String updateSql = """
                UPDATE wallets
                SET balance = balance - ?
                WHERE id = ?
                """;

        try (
                Connection con = DBConnection.getConnection()
        ) {

            PreparedStatement check =
                    con.prepareStatement(checkSql);

            check.setLong(1, walletId);

            ResultSet rs =
                    check.executeQuery();

            if (!rs.next()) {

                System.out.println(
                        "Wallet Not Found."
                );

                return;
            }

            double balance =
                    rs.getDouble("balance");

            if (balance < amount) {

                System.out.println(
                        "Insufficient Wallet Balance."
                );

                return;
            }

            PreparedStatement update =
                    con.prepareStatement(updateSql);

            update.setDouble(1, amount);
            update.setLong(2, walletId);

            update.executeUpdate();

            System.out.println(
                    "Wallet Withdraw Successful."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
