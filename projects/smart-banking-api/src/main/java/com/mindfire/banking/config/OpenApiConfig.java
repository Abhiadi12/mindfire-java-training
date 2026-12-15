package com.mindfire.banking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The title, version and description shown at the top of the Swagger UI page.
 *
 * <p>
 * springdoc builds the rest of the API document by reading the controllers and DTOs.
 * The UI is at {@code /swagger-ui.html} and the raw document at {@code /v3/api-docs}.
 * Both are switched off in the prod profile.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Describes the API as a whole.
     *
     * @param version the application version from the build, or {@code dev} when run from the IDE
     * @return the base OpenAPI document that springdoc fills with the endpoints
     */
    @Bean
    public OpenAPI bankingOpenApi(@Value("${spring.application.version:dev}") String version) {
        return new OpenAPI().info(new Info()
                .title("Smart Banking API")
                .version(version)
                .description("""
                        Customers, accounts, deposits, withdrawals, transfers and transaction history.

                        Every response uses the same envelope: `success`, `message`, `data` on success, \
                        and `errorCode`, `errors`, `path` on failure."""));
    }
}
