package com.example.weatherapi.interview.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI configuration for Swagger documentation
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Weather Sensor Readings API")
                        .version("1.0")
                        .description("API to register sensor readings and query metric averages. " +
                                "All date parameters use yyyy-MM-dd format (e.g., 2025-01-15). " +
                                "Supported metrics: temperature, humidity, pressure."));
    }

}
