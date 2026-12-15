package com.mindfire.banking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A bank customer, one row of the {@code customer} table.
 *
 * <p>
 * There is no {@code toString}, so the email and phone never end up in logs by accident.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
}
