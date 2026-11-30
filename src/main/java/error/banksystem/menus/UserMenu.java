/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.menus;

import error.banksystem.repository.AccountRepository;
import java.util.Scanner;

public class UserMenu {

    private static final AccountRepository repository =
            new AccountRepository();

    public static void show(Scanner scanner) {

        while (true) {

            System.out.println("\n=== USER MENU ===");

            System.out.println("1. View Accounts");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View Wallet");
            System.out.println("6. Request Loan");
            System.out.println("7. View My Loans");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1:

                    repository.viewAllAccounts();
                    break;

                case 2:

                    System.out.print("Account Number: ");
                    String depositAccount =
                            scanner.next();

                    System.out.print("Amount: ");
                    double depositAmount =
                            scanner.nextDouble();

                    repository.deposit(
                            depositAccount,
                            depositAmount
                    );

                    break;

                case 3:

                    System.out.print("Account Number: ");
                    String withdrawAccount =
                            scanner.next();

                    System.out.print("Amount: ");
                    double withdrawAmount =
                            scanner.nextDouble();

                    repository.withdraw(
                            withdrawAccount,
                            withdrawAmount
                    );

                    break;

                case 4:

                    System.out.print("From Account: ");
                    String fromAccount =
                            scanner.next();

                    System.out.print("To Account: ");
                    String toAccount =
                            scanner.next();

                    System.out.print("Amount: ");
                    double transferAmount =
                            scanner.nextDouble();

                    repository.transfer(
                            fromAccount,
                            toAccount,
                            transferAmount
                    );

                    break;

                case 5:

                    System.out.println(
                            "Wallet Feature Coming Soon"
                    );

                    break;

                case 6:

                    System.out.println(
                            "Loan Request Feature Coming Soon"
                    );

                    break;

                case 7:

                    System.out.println(
                            "View Loans Feature Coming Soon"
                    );

                    break;

                case 0:

                    System.out.println(
                            "Logging Out..."
                    );

                    return;

                default:

                    System.out.println(
                            "Invalid Choice!"
                    );
            }
        }
    }
}