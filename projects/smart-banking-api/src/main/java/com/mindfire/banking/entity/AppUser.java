package com.mindfire.banking.entity;

import com.mindfire.banking.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A login, one row of the {@code app_user} table.
 *
 * <p>
 * Holds only the BCrypt hash of the password, never the password itself. There is no
 * {@code toString}, so the username and hash never end up in logs by accident.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    private Long id;
    private String username;
    private String passwordHash;
    private Role role;
    private Long customerId;
    private LocalDateTime createdAt;
}
