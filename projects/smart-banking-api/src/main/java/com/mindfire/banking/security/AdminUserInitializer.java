package com.mindfire.banking.security;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * Creates the first admin login at startup, from {@code banking.admin.*}.
 *
 * <p>
 * Without it nobody could log in to create the first customer. If the admin already exists,
 * it is left as it is, so a restart never resets the admin's password.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminUserInitializer implements ApplicationRunner {

    private final BankingProperties bankingProperties;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates the admin if no login has the configured username.
     *
     * @param args the startup arguments, not used here
     * @throws IllegalStateException if the username already belongs to a customer login
     */
    @Override
    public void run(ApplicationArguments args) {
        BankingProperties.Admin admin = bankingProperties.admin();
        String username = admin.username().toLowerCase(Locale.ROOT);

        Optional<AppUser> existing = appUserRepository.findByUsername(username);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("banking.admin.username is already used by a customer login");
            }
            log.info("Admin login already exists, nothing to create");
            return;
        }

        AppUser saved = appUserRepository.save(AppUser.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(admin.password()))
                .role(Role.ADMIN)
                .build());
        log.info("Admin login created with id {}", saved.getId());
    }
}
