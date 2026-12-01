package com.mindfire.banking;

import com.mindfire.banking.controller.BankingController;
import com.mindfire.banking.repository.CustomerRepository;
import com.mindfire.banking.repository.InMemoryCustomerRepository;
import com.mindfire.banking.service.CustomerService;
import com.mindfire.banking.service.CustomerServiceImpl;
import com.mindfire.banking.util.IdGenerator;
import com.mindfire.banking.validation.CustomerValidator;
import java.util.Scanner;

/**
 * Entry point and composition root of the Smart Banking System.
 *
 * <p>
 * This is the one place where objects are created and wired together.
 * The class only holds static methods, so it cannot be instantiated.
 */
public final class Main {

    private static final String APP_NAME = "Smart Banking System";

    private Main() {
    }

    /**
     * Starts the application: creates the objects, connects them, and runs the
     * menu.
     * The Scanner is closed automatically when the menu ends.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args) {
        System.out.println(banner());

        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        CustomerService customerService = new CustomerServiceImpl(
                customerRepository, new CustomerValidator(), new IdGenerator("CUS"));

        try (Scanner scanner = new Scanner(System.in)) {
            BankingController controller = new BankingController(scanner, customerService);
            controller.start();
        }
    }

    /**
     * Builds the start-up banner: the app name framed by lines that match its
     * width.
     *
     * @return the three-line banner
     */
    private static String banner() {
        String line = "=".repeat(APP_NAME.length() + 4);
        return line + System.lineSeparator()
                + "  " + APP_NAME + System.lineSeparator()
                + line;
    }
}
