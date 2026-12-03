/*package error.banksystem;

import error.banksystem.database.DBConnection;
import error.banksystem.menus.AdminMenu;
import error.banksystem.menus.EmployeeMenu;
import error.banksystem.menus.ManagerMenu;
import error.banksystem.menus.UserMenu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import error.banksystem.server.LoginServer;

public class BankSystem {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println("      BANK MANAGEMENT SYSTEM");
        System.out.println("=================================");

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        String sql =
                "SELECT * FROM users WHERE username=?";

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(1, username);

            ResultSet rs =
                    ps.executeQuery();

            if (!rs.next()) {

                System.out.println(
                        "User not found!"
                );

                return;
            }

            String dbPassword =
                    rs.getString("password");

            if (!dbPassword.equals(password)) {

                System.out.println(
                        "Wrong password!"
                );

                return;
            }
            long userId =
        rs.getLong("id");
            String role =
                    rs.getString("role");

            System.out.println(
                    "\nWelcome "
                    + rs.getString("username")
            );

            switch (role) {

                case "USER":
                    UserMenu.show(
                    scanner,
                    userId
                    );
                    break;

                case "BANK_EMPLOYEE":
                    EmployeeMenu.show(scanner);
                    break;

                case "BANK_MANAGER":
                    ManagerMenu.show(scanner);
                    break;

                case "SYSTEM_ADMIN":
                    AdminMenu.show(scanner);
                    break;

                default:
                    System.out.println(
                            "Unknown Role!"
                    );
            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        scanner.close();
    }
}*/
package error.banksystem;

import error.banksystem.server.LoginServer;

public class BankSystem {

    public static void main(String[] args)
            throws Exception {

        LoginServer.start();
    }
}