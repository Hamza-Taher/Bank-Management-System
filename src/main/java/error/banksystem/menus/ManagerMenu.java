/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.menus;

import java.util.Scanner;

public class ManagerMenu {

    public static void show(Scanner scanner) {

        while (true) {

            System.out.println("\n=== MANAGER MENU ===");

            System.out.println("1. Approve Loans");
            System.out.println("2. Reject Loans");
            System.out.println("3. View Reports");
            System.out.println("4. Manage Employees");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1 ->
                    System.out.println("Approving Loans...");

                case 2 ->
                    System.out.println("Rejecting Loans...");

                case 3 ->
                    System.out.println("Generating Reports...");

                case 4 ->
                    System.out.println("Managing Employees...");

                case 0 -> {
                    System.out.println("Logging Out...");
                    return;
                }

                default ->
                    System.out.println("Invalid Choice!");
            }
        }
    }
}
