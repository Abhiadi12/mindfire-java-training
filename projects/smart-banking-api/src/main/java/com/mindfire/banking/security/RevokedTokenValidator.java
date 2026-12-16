package com.mindfire.banking.security;

import com.mindfire.banking.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Refuses tokens that were logged out.
 *
 * <p>
 * The {@link org.springframework.security.oauth2.jwt.JwtDecoder} runs this after it has checked
 * the signature and expiry. A refused token gets HTTP 401, like an expired one.
 */
@Component
@RequiredArgsConstructor
public class RevokedTokenValidator implements OAuth2TokenValidator<Jwt> {

    private final RevokedTokenRepository revokedTokenRepository;

    /**
     * Fails if the token has no id or its id is in the {@code revoked_token} table.
     *
     * @param jwt the token, already known to be correctly signed
     * @return success, or a failure with the reason
     */
    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        String jti = jwt.getId();
        if (jti == null || revokedTokenRepository.existsByJti(jti)) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "The token has been logged out", null));
        }
        return OAuth2TokenValidatorResult.success();
    }
}
