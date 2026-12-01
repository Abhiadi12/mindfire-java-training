package com.mindfire.banking.controller;

import java.util.Scanner;

/**
 * Console menu of the app. It reads the user's choice and runs the matching option.
 *
 * <p>
 * The controller only talks to the user. Business rules will live in services,
 * which are added to this class step by step.
 */
public class BankingController {

    private static final int EXIT = 0;

    private final Scanner scanner;
    private boolean running;

    /**
     * Creates the controller. The Scanner is passed in from Main instead of being
     * created here, so Main decides where input comes from.
     *
     * @param scanner reads what the user types
     */
    public BankingController(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Shows the menu again and again until the user chooses Exit.
     */
    public void start() {
        running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            handle(choice);
        }
        System.out.println("Thank you for banking with us. Goodbye!");
    }

    /**
     * Runs the option the user picked.
     */
    private void handle(int choice) {
        switch (choice) {
            case EXIT -> running = false;
            case 1, 2, 3, 4, 5, 6, 7, 8, 9 -> System.out.println("This option is not available yet.");
            default -> System.out.println("Invalid option: " + choice + ". Please choose 0 to 9.");
        }
    }

    /**
     * Prints the list of options.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("------------- MENU -------------");
        System.out.println("1. Create customer");
        System.out.println("2. View all customers");
        System.out.println("3. Update customer contact");
        System.out.println("4. Create account");
        System.out.println("5. Check balance");
        System.out.println("6. Deposit");
        System.out.println("7. Withdraw");
        System.out.println("8. Transfer");
        System.out.println("9. View transaction history");
        System.out.println("0. Exit");
        System.out.println("--------------------------------");
    }

    /**
     * Asks until the user types a whole number. If the input ends (Ctrl+D), it returns Exit.
     *
     * @param prompt text shown before reading
     * @return the number typed
     */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println();
                return EXIT;
            }
            String input = scanner.nextLine().strip();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
