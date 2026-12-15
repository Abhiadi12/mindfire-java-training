package com.mindfire.banking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * The bank that owns the accounts, one row of the {@code bank} table.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bank {

    private Long id;
    private String name;
    private String code;
    private LocalDateTime createdAt;
}
