/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.repository;

import error.banksystem.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RequestRepository {

    public void viewAllRequests() {

        String sql = "SELECT * FROM bank_requests";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== REQUESTS =====");

            while (rs.next()) {

                System.out.println(
                        "ID: " + rs.getLong("id")
                        + " | User ID: " + rs.getLong("user_id")
                        + " | Type: " + rs.getString("request_type")
                        + " | Status: " + rs.getString("request_status")
                        + " | Description: " + rs.getString("description")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void approveRequest(long requestId) {

        String sql = """
                UPDATE bank_requests
                SET request_status='APPROVED'
                WHERE id=?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, requestId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Request Approved Successfully."
                );

            } else {

                System.out.println(
                        "Request Not Found."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rejectRequest(long requestId) {

        String sql = """
                UPDATE bank_requests
                SET request_status='REJECTED'
                WHERE id=?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, requestId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Request Rejected Successfully."
                );

            } else {

                System.out.println(
                        "Request Not Found."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
