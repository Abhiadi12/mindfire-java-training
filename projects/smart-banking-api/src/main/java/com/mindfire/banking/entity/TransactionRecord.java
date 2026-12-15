package com.mindfire.banking.entity;

import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One money movement on one account, one row of the {@code transaction_record} table.
 *
 * <p>
 * Named {@code TransactionRecord}, not {@code Transaction}, so it is never confused with
 * Spring's {@code @Transactional} or a database transaction.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRecord {

    private Long id;
    private Long accountId;
    private TransactionType type;
    private TransactionStatus status;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String referenceId;
    private String counterpartyAccountNumber;
    private String failureReason;
    private LocalDateTime createdAt;
}
