/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package error.banksystem.menus;

import error.banksystem.repository.RequestRepository;
import java.util.Scanner;
import error.banksystem.repository.UserRepository;

public class EmployeeMenu {

    private static final RequestRepository repository =
            new RequestRepository();
    private static final UserRepository
        userRepository =
        new UserRepository();
    public static void show(Scanner scanner) {

        while (true) {

            System.out.println("\n=== EMPLOYEE MENU ===");

            System.out.println("1. View Requests");
            System.out.println("2. Approve Request");
            System.out.println("3. Reject Request");
            System.out.println("4. View Customers");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1:

                    repository.viewAllRequests();
                    break;

                case 2:

                    System.out.print(
                            "Request ID: "
                    );

                    long approveId =
                            scanner.nextLong();

                    repository.approveRequest(
                            approveId
                    );

                    break;

                case 3:

                    System.out.print(
                            "Request ID: "
                    );

                    long rejectId =
                            scanner.nextLong();

                    repository.rejectRequest(
                            rejectId
                    );

                    break;

                case 4:

                    userRepository.viewCustomers();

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