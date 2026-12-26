package com.mindfire.leave.employee.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The title and description at the top of the Swagger page. springdoc finds the endpoints itself.
 * The page is at {@code /swagger-ui.html} and is switched off in prod.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Describes the API as a whole.
     *
     * @return the document that springdoc fills with the endpoints
     */
    @Bean
    public OpenAPI employeeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Employee Service API")
                .version("v1")
                .description("Departments and employees. Every response has the same shape: success, message and "
                        + "data, or errorCode, errors and path when something is wrong."));
    }
}
