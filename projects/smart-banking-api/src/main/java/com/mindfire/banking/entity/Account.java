package com.mindfire.banking.entity;

import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A customer's bank account, one row of the {@code account} table.
 *
 * <p>
 * The internal {@code id} is never sent to clients. They use {@code accountNumber}.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    private Long id;
    private String accountNumber;
    private Long customerId;
    private Long bankId;
    private AccountType accountType;
    private AccountStatus status;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
