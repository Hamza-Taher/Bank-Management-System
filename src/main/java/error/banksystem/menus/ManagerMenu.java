/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.menus;

import error.banksystem.repository.LoanRepository;
import java.util.Scanner;

public class ManagerMenu {

    private static final LoanRepository repository =
            new LoanRepository();

    public static void show(Scanner scanner) {

        while (true) {

            System.out.println(
                    "\n=== MANAGER MENU ==="
            );

            System.out.println(
                    "1. View Loans"
            );

            System.out.println(
                    "2. Approve Loan"
            );

            System.out.println(
                    "3. Reject Loan"
            );

            System.out.println(
                    "0. Logout"
            );

            System.out.print(
                    "Choice: "
            );

            int choice =
                    scanner.nextInt();

            switch (choice) {

                case 1:

                    repository.viewAllLoans();
                    break;

                case 2:

                    System.out.print(
                            "Loan ID: "
                    );

                    long approveId =
                            scanner.nextLong();

                    repository.approveLoan(
                            approveId
                    );

                    break;

                case 3:

                    System.out.print(
                            "Loan ID: "
                    );

                    long rejectId =
                            scanner.nextLong();

                    repository.rejectLoan(
                            rejectId
                    );

                    break;

                case 0:
                    return;

                default:

                    System.out.println(
                            "Invalid Choice!"
                    );
            }
        }
    }
}