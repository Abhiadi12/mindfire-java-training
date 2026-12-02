package com.mindfire.banking.controller;

import com.mindfire.banking.dto.AccountResponse;
import com.mindfire.banking.dto.CreateAccountRequest;
import com.mindfire.banking.dto.CreateCustomerRequest;
import com.mindfire.banking.dto.CustomerResponse;
import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;
import com.mindfire.banking.dto.TransferRequest;
import com.mindfire.banking.dto.TransferResponse;
import com.mindfire.banking.dto.WithdrawRequest;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.BankingException;
import com.mindfire.banking.service.AccountService;
import com.mindfire.banking.service.CustomerService;
import com.mindfire.banking.service.TransactionService;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu of the app. It reads the user's choice and runs the matching
 * option.
 *
 * <p>
 * The controller only talks to the user. All business rules live in the services.
 */
public class BankingController {

    private static final int EXIT = 0;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final Scanner scanner;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private boolean running;

    /**
     * Creates the controller. Everything it needs is passed in from Main,
     * so Main decides where input comes from and which services are used.
     *
     * @param scanner            reads what the user types
     * @param customerService    customer use cases
     * @param accountService     account use cases
     * @param transactionService money movement use cases
     */
    public BankingController(Scanner scanner, CustomerService customerService,
            AccountService accountService, TransactionService transactionService) {
        this.scanner = scanner;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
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
                case 3 -> createAccount();
                case 4 -> checkBalance();
                case 5 -> deposit();
                case 6 -> withdraw();
                case 7 -> transfer();
                case 8 -> viewTransactionHistory();
                default -> System.out.println("Invalid option: " + choice + ". Please choose 0 to 8.");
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
     * Menu option 3: opens an account for an existing customer.
     */
    private void createAccount() {
        System.out.println("\n--- Create account ---");
        String customerId = readLine("Customer ID     : ");
        AccountType type = readAccountType();
        BigDecimal openingBalance = readAmount("Opening balance : ", "Opening balance");

        AccountResponse account = accountService.createAccount(
                new CreateAccountRequest(customerId, type, openingBalance));

        System.out.println("\nAccount created successfully.");
        System.out.println("Account number : " + account.accountNumber());
        System.out.println("Customer       : " + account.customerId());
        System.out.println("Type           : " + account.type().getDisplayName());
        System.out.println("Balance        : " + account.balance());
    }

    /**
     * Menu option 4: shows the balance of an account.
     */
    private void checkBalance() {
        System.out.println("\n--- Check balance ---");
        String accountNumber = readLine("Account number : ");

        AccountResponse account = accountService.getAccount(accountNumber);

        System.out.println("\nAccount number : " + account.accountNumber());
        System.out.println("Type           : " + account.type().getDisplayName());
        System.out.println("Status         : " + account.status());
        System.out.println("Balance        : " + account.balance());
    }

    /**
     * Menu option 5: puts money into an account.
     */
    private void deposit() {
        System.out.println("\n--- Deposit ---");
        String accountNumber = readLine("Account number : ");
        BigDecimal amount = readAmount("Amount         : ", "Amount");

        TransactionResponse transaction = transactionService.deposit(new DepositRequest(accountNumber, amount));

        System.out.println("\nDeposit successful.");
        System.out.println("Transaction ID : " + transaction.transactionId());
        System.out.println("Amount         : " + transaction.amount());
        System.out.println("New balance    : " + transaction.balanceAfter());
    }

    /**
     * Menu option 6: takes money out of an account.
     */
    private void withdraw() {
        System.out.println("\n--- Withdraw ---");
        String accountNumber = readLine("Account number : ");
        BigDecimal amount = readAmount("Amount         : ", "Amount");

        TransactionResponse transaction = transactionService.withdraw(new WithdrawRequest(accountNumber, amount));

        System.out.println("\nWithdrawal successful.");
        System.out.println("Transaction ID : " + transaction.transactionId());
        System.out.println("Amount         : " + transaction.amount());
        System.out.println("New balance    : " + transaction.balanceAfter());
    }

    /**
     * Menu option 7: moves money from one account to another.
     */
    private void transfer() {
        System.out.println("\n--- Transfer ---");
        String from = readLine("From account : ");
        String to = readLine("To account   : ");
        BigDecimal amount = readAmount("Amount       : ", "Amount");

        TransferResponse transfer = transactionService.transfer(new TransferRequest(from, to, amount));

        System.out.println("\nTransfer successful.");
        System.out.println("Reference    : " + transfer.referenceId());
        System.out.println("From         : " + transfer.fromAccountNumber());
        System.out.println("To           : " + transfer.toAccountNumber());
        System.out.println("Amount       : " + transfer.amount());
        System.out.println("Your balance : " + transfer.fromBalanceAfter());
    }

    /**
     * Menu option 8: prints every transaction of an account, oldest first, like a bank statement.
     */
    private void viewTransactionHistory() {
        String accountNumber = readLine("\nAccount number : ");
        List<TransactionResponse> history = transactionService.getHistory(accountNumber);

        System.out.println("\n--- Transaction history: " + accountNumber.strip().toUpperCase() + " ---");
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        String format = "%-8s %-17s %-13s %-8s %12s %12s  %s%n";
        System.out.printf(format, "ID", "DATE & TIME", "TYPE", "STATUS", "AMOUNT", "BALANCE", "DETAILS");
        for (TransactionResponse t : history) {
            System.out.printf(format, t.transactionId(), t.timestamp().format(DATE_TIME), t.type(),
                    t.status(), signedAmount(t), t.balanceAfter(), details(t));
        }
        System.out.println("Total: " + history.size());
    }

    /**
     * Shows money in with "+" and money out with "-". A FAILED transaction moved no money,
     * so it gets no sign.
     */
    private String signedAmount(TransactionResponse t) {
        if (t.status() == TransactionStatus.FAILED) {
            return t.amount().toString();
        }
        return (t.type().isCredit() ? "+" : "-") + t.amount();
    }

    /**
     * Builds the details column: who the transfer was with, and why a transaction failed.
     */
    private String details(TransactionResponse t) {
        String details = "";
        if (t.referenceId() != null) {
            String direction = t.type() == TransactionType.TRANSFER_OUT ? "To " : "From ";
            details = direction + t.counterpartyAccountNumber() + " (" + t.referenceId() + ")";
        }
        if (t.failureReason() != null) {
            details = details.isEmpty() ? t.failureReason() : details + " - " + t.failureReason();
        }
        return details;
    }

    /**
     * Lists the account types from the AccountType enum and reads the user's
     * choice.
     * A new type added to the enum shows up here without changing this method.
     *
     * @return the chosen type
     * @throws BadInputException if the number is not in the list
     */
    private AccountType readAccountType() {
        AccountType[] types = AccountType.values();
        System.out.println("\nAccount types:");
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i].getDisplayName()
                    + " (minimum balance " + types[i].getMinimumBalance() + ")");
        }
        int choice = readInt("Choose type     : ");
        if (choice < 1 || choice > types.length) {
            throw new BadInputException("Invalid account type: choose 1 to " + types.length);
        }
        return types[choice - 1];
    }

    /**
     * Reads a money amount typed as text, for example "5000" or "250.50".
     *
     * @param prompt text shown before reading
     * @param field  name used in the error message
     * @return the amount
     * @throws BadInputException if the text is not a number
     */
    private BigDecimal readAmount(String prompt, String field) {
        String input = readLine(prompt);
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            throw new BadInputException(field + " must be a number");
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
        System.out.println("3. Create account");
        System.out.println("4. Check balance");
        System.out.println("5. Deposit");
        System.out.println("6. Withdraw");
        System.out.println("7. Transfer");
        System.out.println("8. View transaction history");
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
