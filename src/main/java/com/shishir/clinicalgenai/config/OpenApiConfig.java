package com.shishir.clinicalgenai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Publishes API documentation at /swagger-ui.html and /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI clinicalGenAiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Clinical GenAI Service")
                .version("0.1.0")
                .description("Spring Boot REST service that integrates a GenAI model "
                        + "to structure synthetic, non-PHI clinical notes."));
    }
}
