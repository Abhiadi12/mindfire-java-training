package com.mindfire.banking.controller;

import com.mindfire.banking.dto.CreateCustomerRequest;
import com.mindfire.banking.dto.CustomerResponse;
import com.mindfire.banking.exception.BankingException;
import com.mindfire.banking.service.CustomerService;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu of the app. It reads the user's choice and runs the matching
 * option.
 *
 * <p>
 * The controller only talks to the user. Business rules will live in services,
 * which are added to this class step by step.
 */
public class BankingController {

    private static final int EXIT = 0;

    private final Scanner scanner;
    private final CustomerService customerService;
    private boolean running;

    /**
     * Creates the controller. Everything it needs is passed in from Main,
     * so Main decides where input comes from and which services are used.
     *
     * @param scanner         reads what the user types
     * @param customerService customer use cases
     */
    public BankingController(Scanner scanner, CustomerService customerService) {
        this.scanner = scanner;
        this.customerService = customerService;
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
     * Runs the option the user picked. A business error is shown as a message,
     * and the menu appears again.
     */
    private void handle(int choice) {
        try {
            switch (choice) {
                case EXIT -> running = false;
                case 1 -> createCustomer();
                case 2 -> viewAllCustomers();
                case 3, 4, 5, 6, 7, 8, 9 -> System.out.println("This option is not available yet.");
                default -> System.out.println("Invalid option: " + choice + ". Please choose 0 to 9.");
            }
        } catch (BankingException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Menu option 1: reads the customer's details and registers them.
     */
    private void createCustomer() {
        System.out.println("\n--- Create customer ---");
        String fullName = readLine("Full name : ");
        String email = readLine("Email     : ");
        String phone = readLine("Phone     : ");

        CustomerResponse customer = customerService.createCustomer(
                new CreateCustomerRequest(fullName, email, phone));

        System.out.println("\nCustomer created successfully. Customer ID: " + customer.id());
    }

    /**
     * Menu option 2: prints every customer as a table.
     */
    private void viewAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();

        System.out.println("\n--- All customers ---");
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        String format = "%-8s %-25s %-30s %-12s%n";
        System.out.printf(format, "ID", "NAME", "EMAIL", "PHONE");
        for (CustomerResponse customer : customers) {
            System.out.printf(format, customer.id(), customer.fullName(), customer.email(), customer.phone());
        }
        System.out.println("Total: " + customers.size());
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
     * Reads one line of text. Returns an empty string if the input ends (Ctrl+D).
     *
     * @param prompt text shown before reading
     * @return what the user typed, without leading or trailing spaces
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().strip() : "";
    }

    /**
     * Asks until the user types a whole number. If the input ends (Ctrl+D), it
     * returns Exit.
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
