package com.mindfire.banking.security;

import com.mindfire.banking.enums.Role;
import com.mindfire.banking.exception.ForbiddenException;
import com.mindfire.banking.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Checks that a customer only touches their own data. Admins pass every check.
 *
 * <p>
 * The customer id comes from the token's {@code customerId} claim, so no extra lookup of the
 * user is needed.
 */
@Component
@RequiredArgsConstructor
public class AccessChecker {

    private final AccountRepository accountRepository;

    /**
     * Allows admins, and the customer whose id this is.
     *
     * @param customerId the customer being read
     * @param jwt        the caller's token
     * @throws ForbiddenException if a customer asks for someone else
     */
    public void checkCustomer(Long customerId, Jwt jwt) {
        if (isAdmin(jwt) || Objects.equals(customerId, customerIdOf(jwt))) {
            return;
        }
        throw new ForbiddenException("You can only see your own customer details");
    }

    /**
     * Allows admins, and the customer who owns the account.
     *
     * <p>
     * A customer gets 403 both for someone else's account and for an account that does not
     * exist, so customers cannot find out which account numbers exist.
     *
     * @param accountNumber the account being used
     * @param jwt           the caller's token
     * @throws ForbiddenException if a customer asks for an account that is not theirs
     */
    public void checkAccount(String accountNumber, Jwt jwt) {
        if (isAdmin(jwt)) {
            return;
        }
        Long callerCustomerId = customerIdOf(jwt);
        boolean ownsAccount = accountRepository.findByAccountNumber(accountNumber)
                .map(account -> account.getCustomerId().equals(callerCustomerId))
                .orElse(false);
        if (!ownsAccount) {
            throw new ForbiddenException("You can only use your own account");
        }
    }

    /**
     * Tells whether the token belongs to an admin.
     *
     * @param jwt the caller's token
     * @return {@code true} for admins
     */
    private boolean isAdmin(Jwt jwt) {
        return Role.ADMIN.name().equals(jwt.getClaimAsString(JwtConfig.ROLE_CLAIM));
    }

    /**
     * Reads the customer id from the token.
     *
     * @param jwt the caller's token
     * @return the customer id, or {@code null} for admins
     */
    private Long customerIdOf(Jwt jwt) {
        Number customerId = jwt.getClaim(JwtConfig.CUSTOMER_ID_CLAIM);
        return customerId == null ? null : customerId.longValue();
    }
}
