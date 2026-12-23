
package com.bank;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BankService bankService = new BankService();

    public static void main(String[] args) {

        DatabaseConnection.initializeDatabase();

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("       BANK MANAGEMENT SYSTEM");
            System.out.println("================================");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Check Balance");
            System.out.println("5. Transaction History");
            System.out.println("0. Exit");
            System.out.println("================================");

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    System.out.print("Enter account holder name: ");
                    String name = scanner.nextLine().trim();

                    if (name.isEmpty()) {
                        System.out.println("Name cannot be empty!");
                    } else {
                        bankService.createAccount(name);
                    }
                    break;

                case 2:
                    int depositAccount = readInt("Enter account number: ");
                    long depositAmount = readLong("Enter deposit amount: ");

                    bankService.deposit(depositAccount, depositAmount);
                    break;

                case 3:
                    int withdrawAccount = readInt("Enter account number: ");
                    long withdrawAmount = readLong("Enter withdrawal amount: ");

                    bankService.withdraw(withdrawAccount, withdrawAmount);
                    break;

                case 4:
                    int balanceAccount = readInt("Enter account number: ");

                    bankService.checkBalance(balanceAccount);
                    break;

                case 5:
                    int historyAccount = readInt("Enter account number: ");

                    bankService.transactionHistory(historyAccount);
                    break;

                case 0:
                    System.out.println("Thank you for using our banking system!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 0);

        scanner.close();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    private static long readLong(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount!");
            }
        }
    }
}
