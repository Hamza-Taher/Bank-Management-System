/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.repository;

import error.banksystem.database.DBConnection;
import error.banksystem.models.User;
import java.sql.*;
import java.util.Scanner;

public class UserRepository {

    public void viewAllUsers() {

        String sql = "SELECT * FROM users";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("\n===== USERS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getLong("id") + " | "
                        + rs.getString("username") + " | "
                        + rs.getString("email") + " | "
                        + rs.getString("role")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteUser(long id) {

        String sql =
                "DELETE FROM users WHERE id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("User Deleted");
            } else {
                System.out.println("User Not Found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void viewCustomers() {

    String sql =
            "SELECT * FROM users WHERE role='USER'";

    try (
            Connection con = DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery()
    ) {

        System.out.println(
                "\n===== CUSTOMERS ====="
        );

        while (rs.next()) {

            System.out.println(
                    "ID: "
                    + rs.getLong("id")
                    + " | Username: "
                    + rs.getString("username")
                    + " | Email: "
                    + rs.getString("email")
                    + " | Phone: "
                    + rs.getString("phone_number")
            );
        }

    } catch (Exception e) {

        e.printStackTrace();

    }
}
    public void createUser(
            String username,
            String email,
            String password,
            String role,
            String phone
    ) {

        String sql = """
                     INSERT INTO users
                     (username,email,password,role,phone_number)
                     VALUES(?,?,?,?,?)
                     """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setString(5, phone);

            ps.executeUpdate();

            System.out.println("User Created Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
