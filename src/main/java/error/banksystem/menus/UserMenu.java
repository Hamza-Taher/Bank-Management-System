package error.banksystem.menus;

import error.banksystem.repository.AccountRepository;
import error.banksystem.repository.LoanRepository;
import error.banksystem.repository.WalletRepository;

import java.util.Scanner;

public class UserMenu {

    private static final LoanRepository loanRepository =
            new LoanRepository();

    private static final AccountRepository repository =
            new AccountRepository();

    private static final WalletRepository walletRepository =
            new WalletRepository();

    public static void show(
            Scanner scanner,
            long userId) {

        while (true) {

            System.out.println("\n=== USER MENU ===");

            System.out.println("1. View Accounts");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. Wallet Menu");
            System.out.println("6. Request Loan");
            System.out.println("7. View My Loans");
            System.out.println("0. Logout");

            System.out.print("Choice: ");

            int choice = scanner.nextInt();

            switch (choice) {

                case 1:

                    repository.viewAccountsByUser(
                            userId
                    );
                    break;

                case 2:

                    System.out.print(
                            "Account Number: "
                    );

                    String depositAccount =
                            scanner.next();

                    System.out.print(
                            "Amount: "
                    );

                    double depositAmount =
                            scanner.nextDouble();

                    repository.deposit(
                            depositAccount,
                            depositAmount
                    );

                    break;

                case 3:

                    System.out.print(
                            "Account Number: "
                    );

                    String withdrawAccount =
                            scanner.next();

                    System.out.print(
                            "Amount: "
                    );

                    double withdrawAmount =
                            scanner.nextDouble();

                    repository.withdraw(
                            withdrawAccount,
                            withdrawAmount
                    );

                    break;

                case 4:

                    System.out.print(
                            "From Account: "
                    );

                    String fromAccount =
                            scanner.next();

                    System.out.print(
                            "To Account: "
                    );

                    String toAccount =
                            scanner.next();

                    System.out.print(
                            "Amount: "
                    );

                    double transferAmount =
                            scanner.nextDouble();

                    repository.transfer(
                            fromAccount,
                            toAccount,
                            transferAmount
                    );

                    break;

                case 5:

                    walletMenu(
                            scanner,
                            userId
                    );

                    break;

                case 6:

                    System.out.print(
                            "Loan Amount: "
                    );

                    double amount =
                            scanner.nextDouble();

                    System.out.print(
                            "Repayment Months: "
                    );

                    int months =
                            scanner.nextInt();

                    loanRepository.requestLoan(
                            userId,
                            amount,
                            months
                    );

                    break;

                case 7:

                    loanRepository.viewLoansByUser(
                            userId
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

    private static void walletMenu(
            Scanner scanner,
            long userId) {

        while (true) {

            System.out.println(
                    "\n=== WALLET MENU ==="
            );

            System.out.println(
                    "1. View Wallets"
            );

            System.out.println(
                    "2. Create Wallet"
            );

            System.out.println(
                    "3. Deposit To Wallet"
            );

            System.out.println(
                    "4. Withdraw From Wallet"
            );

            System.out.println(
                    "0. Back"
            );

            int choice =
                    scanner.nextInt();

            switch (choice) {

                case 1:

                    walletRepository
                            .viewAllWallets();

                    break;

                case 2:

                    walletRepository
                            .createWallet(
                                    userId
                            );

                    break;

                case 3:

                    System.out.print(
                            "Wallet ID: "
                    );

                    long walletId =
                            scanner.nextLong();

                    System.out.print(
                            "Amount: "
                    );

                    double depositAmount =
                            scanner.nextDouble();

                    walletRepository
                            .depositToWallet(
                                    walletId,
                                    depositAmount
                            );

                    break;

                case 4:

                    System.out.print(
                            "Wallet ID: "
                    );

                    long withdrawWalletId =
                            scanner.nextLong();

                    System.out.print(
                            "Amount: "
                    );

                    double withdrawAmount =
                            scanner.nextDouble();

                    walletRepository
                            .withdrawFromWallet(
                                    withdrawWalletId,
                                    withdrawAmount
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