package com.mindfire.banking.security;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.repository.AppUserRepository;
import com.mindfire.banking.repository.RevokedTokenRepository;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.TestJwts;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the small security helpers. Each {@link Nested} class groups the tests of
 * one helper.
 */
@ExtendWith(MockitoExtension.class)
class SecuritySupportTest {

    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    /**
     * {@link RevokedTokenValidator}: logged-out tokens fail.
     */
    @Nested
    class RevokedTokenValidatorTests {

        /**
         * A token that is not logged out passes.
         */
        @Test
        void liveTokenPasses() {
            when(revokedTokenRepository.existsByJti("test-jti")).thenReturn(false);

            assertThat(new RevokedTokenValidator(revokedTokenRepository).validate(TestJwts.adminJwt()).hasErrors())
                    .isFalse();
        }

        /**
         * A logged-out token fails.
         */
        @Test
        void loggedOutTokenFails() {
            when(revokedTokenRepository.existsByJti("test-jti")).thenReturn(true);

            assertThat(new RevokedTokenValidator(revokedTokenRepository).validate(TestJwts.adminJwt()).hasErrors())
                    .isTrue();
        }

        /**
         * A token without a jti cannot be logged out, so it is refused.
         */
        @Test
        void tokenWithoutJtiFails() {
            Jwt noJti = Jwt.withTokenValue("t").header("alg", "HS256").subject("x").build();

            assertThat(new RevokedTokenValidator(revokedTokenRepository).validate(noJti).hasErrors()).isTrue();
        }
    }

    /**
     * {@link RevokedTokenCleanup}: deletes rows whose token expired before now.
     */
    @Nested
    class RevokedTokenCleanupTests {

        /**
         * The cleanup passes the current time to the repository.
         */
        @Test
        void deletesTokensExpiredBeforeNow() {
            Instant before = Instant.now();

            new RevokedTokenCleanup(revokedTokenRepository).deleteExpiredTokens();

            ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
            verify(revokedTokenRepository).deleteExpiredBefore(captor.capture());
            assertThat(captor.getValue()).isAfterOrEqualTo(before);
        }
    }

    /**
     * {@link AdminUserInitializer}: creates the admin once, never resets it.
     */
    @Nested
    class AdminUserInitializerTests {

        private final BankingProperties properties = new BankingProperties("MFB",
                new BankingProperties.Admin("Admin@Mindfire.Bank", "Admin@12345"), null);

        /**
         * No admin yet: one is created with a hashed password and a lowercase username.
         */
        @Test
        void createsMissingAdmin() {
            when(appUserRepository.findByUsername("admin@mindfire.bank")).thenReturn(Optional.empty());
            when(passwordEncoder.encode("Admin@12345")).thenReturn("hashed");
            when(appUserRepository.save(any(AppUser.class))).thenReturn(TestData.adminUser());

            new AdminUserInitializer(properties, appUserRepository, passwordEncoder).run(null);

            ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
            verify(appUserRepository).save(captor.capture());
            assertThat(captor.getValue().getUsername()).isEqualTo("admin@mindfire.bank");
            assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
            assertThat(captor.getValue().getRole()).isEqualTo(Role.ADMIN);
        }

        /**
         * An existing admin is left as it is.
         */
        @Test
        void keepsExistingAdmin() {
            when(appUserRepository.findByUsername("admin@mindfire.bank")).thenReturn(Optional.of(TestData.adminUser()));

            new AdminUserInitializer(properties, appUserRepository, passwordEncoder).run(null);

            verify(appUserRepository, never()).save(any());
        }

        /**
         * If a customer already has the admin's username, startup stops.
         */
        @Test
        void refusesUsernameOwnedByCustomer() {
            when(appUserRepository.findByUsername("admin@mindfire.bank"))
                    .thenReturn(Optional.of(TestData.customerUser(5L)));

            assertThatThrownBy(() -> new AdminUserInitializer(properties, appUserRepository, passwordEncoder).run(null))
                    .isInstanceOf(IllegalStateException.class);
        }
    }
}
