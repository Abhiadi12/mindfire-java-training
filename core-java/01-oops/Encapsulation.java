// Day 01 - Encapsulation
// WHAT : Wrap data (fields) + the methods that work on that data into one unit (class)
//        and protect the data from direct outside access.
// HOW  : 1) make fields private
//        2) expose controlled access through public methods (getters / business methods)
//        3) put validation inside those methods
//        4) give no setter for fields that must not change (read-only)
// Real world: nobody can do account.balance = 1_00_00_000; money changes only
// through deposit() / withdraw() which apply the bank's rules.

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class BankAccount {
    private final String accountNumber; // read-only: no setter
    private final String holderName;
    private double balance; // hidden: changed only via methods
    private final List<String> transactions = new ArrayList<>();

    private static final double MIN_BALANCE = 1000;

    BankAccount(String accountNumber, String holderName, double openingBalance) {
        if (openingBalance < MIN_BALANCE) {
            throw new IllegalArgumentException("Opening balance must be at least " + MIN_BALANCE);
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = openingBalance;
        transactions.add("OPEN  +" + openingBalance);
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
        transactions.add("CR    +" + amount);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }
        if (balance - amount < MIN_BALANCE) {
            throw new IllegalStateException("Insufficient funds: minimum balance " + MIN_BALANCE + " required");
        }
        balance -= amount;
        transactions.add("DR    -" + amount);
    }

    // Getter only - no setBalance()
    public double getBalance() {
        return balance;
    }

    // Mask sensitive data when exposing it
    public String getAccountNumber() {
        return "XXXXXX" + accountNumber.substring(accountNumber.length() - 4);
    }

    public String getHolderName() {
        return holderName;
    }

    // Return an unmodifiable view so callers cannot tamper with history
    public List<String> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}

public class Encapsulation {
    public static void main(String[] args) {
        BankAccount acc = new BankAccount("123456789012", "Rahul Sharma", 5000);

        acc.deposit(2000);
        acc.withdraw(1500);

        System.out.println("Holder  : " + acc.getHolderName());
        System.out.println("Account : " + acc.getAccountNumber());
        System.out.println("Balance : " + acc.getBalance());

        // acc.balance = 99999999; // compile error: balance has private access

        try {
            acc.withdraw(10000); // rule enforced inside the class
        } catch (IllegalStateException e) {
            System.out.println("Blocked : " + e.getMessage());
        }

        try {
            acc.getTransactions().add("CR +1000000"); // trying to fake a transaction
        } catch (UnsupportedOperationException e) {
            System.out.println("Blocked : transaction history is read-only");
        }

        System.out.println("History : " + acc.getTransactions());
    }
}
