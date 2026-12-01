package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Account;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps accounts in a Map while the app runs, keyed by account id. Data is lost
 * when the app stops.
 */
public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public Account save(Account account) {
        accounts.put(account.getId(), account);
        return account;
    }

    @Override
    public boolean existsByCustomerId(String customerId) {
        return accounts.values().stream()
                .anyMatch(account -> account.getCustomerId().equals(customerId));
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accounts.values().stream()
                .filter(account -> account.getAccountNumber().equals(accountNumber))
                .findFirst();
    }
}
