package error.banksystem.menus;

import error.banksystem.repository.TransactionRepository;
import error.banksystem.repository.UserRepository;
import java.util.Scanner;

public class AdminMenu {

    private static final UserRepository repository =
            new UserRepository();

    private static final TransactionRepository
            transactionRepository =
            new TransactionRepository();

    public static void show(Scanner scanner) {

        while (true) {

            System.out.println("\n=== ADMIN MENU ===");

            System.out.println("1. View All Users");
            System.out.println("2. Create User");
            System.out.println("3. Delete User");
            System.out.println("4. View Transactions");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    repository.viewAllUsers();
                    break;

                case 2:
                    createUser(scanner);
                    break;

                case 3:
                    deleteUser(scanner);
                    break;

                case 4:
                    transactionRepository
                            .viewAllTransactions();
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

    private static void createUser(
            Scanner scanner) {

        System.out.print("Username: ");
        String username =
                scanner.nextLine();

        System.out.print("Email: ");
        String email =
                scanner.nextLine();

        System.out.print("Password: ");
        String password =
                scanner.nextLine();

        System.out.print(
                "Role (USER/BANK_EMPLOYEE/BANK_MANAGER/SYSTEM_ADMIN): "
        );

        String role =
                scanner.nextLine();

        System.out.print("Phone Number: ");

        String phone =
                scanner.nextLine();

        repository.createUser(
                username,
                email,
                password,
                role,
                phone
        );
    }

    private static void deleteUser(
            Scanner scanner) {

        System.out.print(
                "Enter User ID: "
        );

        long id =
                scanner.nextLong();

        scanner.nextLine();

        repository.deleteUser(id);
    }
}
