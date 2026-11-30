/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */package error.banksystem.menus;

import java.util.Scanner;

public class EmployeeMenu {

    public static void show(Scanner scanner) {

        while (true) {

            System.out.println("\n=== EMPLOYEE MENU ===");

            System.out.println("1. View Customers");
            System.out.println("2. Process Requests");
            System.out.println("3. Open Account");
            System.out.println("4. View Transactions");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1 ->
                    System.out.println("Viewing Customers...");

                case 2 ->
                    System.out.println("Processing Requests...");

                case 3 ->
                    System.out.println("Opening New Account...");

                case 4 ->
                    System.out.println("Viewing Transactions...");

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
