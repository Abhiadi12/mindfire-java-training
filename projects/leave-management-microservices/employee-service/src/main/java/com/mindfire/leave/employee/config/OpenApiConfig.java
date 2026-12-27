package com.mindfire.leave.employee.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The title, description and Authorize button of the Swagger page. springdoc finds the endpoints itself.
 * The page is at {@code /swagger-ui.html} and is switched off in prod.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    /**
     * Describes the API as a whole. Every endpoint needs a token unless it says otherwise.
     *
     * @return the document that springdoc fills with the endpoints
     */
    @Bean
    public OpenAPI employeeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Service API")
                        .version("v1")
                        .description("Login, departments and employees. Log in, then click Authorize and paste the "
                                + "token. Every response has the same shape: success, message and data, or errorCode, "
                                + "errors and path when something is wrong."))
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
