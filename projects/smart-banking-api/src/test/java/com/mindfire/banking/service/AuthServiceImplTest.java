package com.mindfire.banking.service;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.dto.request.LoginRequest;
import com.mindfire.banking.dto.response.LoginResponse;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.exception.InvalidCredentialsException;
import com.mindfire.banking.repository.AppUserRepository;
import com.mindfire.banking.repository.RevokedTokenRepository;
import com.mindfire.banking.security.JwtConfig;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.TestJwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthServiceImpl}. The encoder is mocked, so the test checks which
 * claims go into the token without signing anything.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtEncoder jwtEncoder;

    @Captor
    private ArgumentCaptor<JwtEncoderParameters> parametersCaptor;

    private AuthServiceImpl authService;

    /**
     * Builds the service with a real properties record: 30-minute tokens.
     */
    @BeforeEach
    void setUp() {
        BankingProperties properties = new BankingProperties("MFB", null,
                new BankingProperties.Token("a-test-secret-that-is-32-chars-long", 30));
        authService = new AuthServiceImpl(appUserRepository, revokedTokenRepository, passwordEncoder, jwtEncoder,
                properties);
    }

    /**
     * A customer logs in with any letter case and gets a token with role and customer id.
     */
    @Test
    void customerLoginPutsRoleAndCustomerIdInToken() {
        when(appUserRepository.findByUsername("asha@example.com")).thenReturn(Optional.of(TestData.customerUser(5L)));
        when(passwordEncoder.matches("Asha@2026", "$2a$10$hash")).thenReturn(true);
        when(jwtEncoder.encode(any())).thenReturn(TestJwts.customerJwt(5L));

        LoginResponse response = authService.login(new LoginRequest("Asha@Example.COM", "Asha@2026"));

        assertThat(response.accessToken()).isEqualTo("test-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresInSeconds()).isEqualTo(1800);
        assertThat(response.role()).isEqualTo(Role.CUSTOMER);

        verify(jwtEncoder).encode(parametersCaptor.capture());
        JwtClaimsSet claims = parametersCaptor.getValue().getClaims();
        assertThat(claims.getSubject()).isEqualTo("asha@example.com");
        assertThat(claims.getId()).isNotBlank();
        assertThat((String) claims.getClaim(JwtConfig.ROLE_CLAIM)).isEqualTo("CUSTOMER");
        assertThat((Long) claims.getClaim(JwtConfig.CUSTOMER_ID_CLAIM)).isEqualTo(5L);
    }

    /**
     * The admin token has no customer id claim.
     */
    @Test
    void adminTokenHasNoCustomerId() {
        when(appUserRepository.findByUsername("admin@mindfire.bank")).thenReturn(Optional.of(TestData.adminUser()));
        when(passwordEncoder.matches("Admin@12345", "$2a$10$hash")).thenReturn(true);
        when(jwtEncoder.encode(any())).thenReturn(TestJwts.adminJwt());

        authService.login(new LoginRequest("admin@mindfire.bank", "Admin@12345"));

        verify(jwtEncoder).encode(parametersCaptor.capture());
        assertThat(parametersCaptor.getValue().getClaims().getClaims()).doesNotContainKey(JwtConfig.CUSTOMER_ID_CLAIM);
    }

    /**
     * A wrong password gives the general error and no token is made.
     */
    @Test
    void wrongPasswordIsRejected() {
        when(appUserRepository.findByUsername("asha@example.com")).thenReturn(Optional.of(TestData.customerUser(5L)));
        when(passwordEncoder.matches("wrong-pass1", "$2a$10$hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("asha@example.com", "wrong-pass1")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid username or password");

        verifyNoInteractions(jwtEncoder);
    }

    /**
     * An unknown user gets exactly the same error as a wrong password.
     */
    @Test
    void unknownUserGetsSameError() {
        when(appUserRepository.findByUsername("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@example.com", "whatever1")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid username or password");
    }

    /**
     * Logout stores the token id and expiry, never the token itself.
     */
    @Test
    void logoutStoresJtiAndExpiry() {
        Jwt jwt = TestJwts.customerJwt(5L);

        authService.logout(jwt);

        verify(revokedTokenRepository).save("test-jti", jwt.getExpiresAt());
    }
}
