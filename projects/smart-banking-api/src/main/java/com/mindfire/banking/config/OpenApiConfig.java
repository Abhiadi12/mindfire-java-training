package com.mindfire.banking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The title, version and description shown at the top of the Swagger UI page, and the
 * Authorize button for the login token.
 *
 * <p>
 * springdoc builds the rest of the API document by reading the controllers and DTOs.
 * The UI is at {@code /swagger-ui.html} and the raw document at {@code /v3/api-docs}.
 * Both are switched off in the prod profile.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    /**
     * Describes the API as a whole. Every endpoint needs the bearer token unless it says otherwise.
     *
     * @param version the application version from the build, or {@code dev} when run from the IDE
     * @return the base OpenAPI document that springdoc fills with the endpoints
     */
    @Bean
    public OpenAPI bankingOpenApi(@Value("${spring.application.version:dev}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Banking API")
                        .version(version)
                        .description("""
                                Customers, accounts, deposits, withdrawals, transfers and transaction history.

                                Log in with `POST /api/v1/auth/login`, then click **Authorize** and paste the token.

                                Every response uses the same envelope: `success`, `message`, `data` on success, \
                                and `errorCode`, `errors`, `path` on failure."""))
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
