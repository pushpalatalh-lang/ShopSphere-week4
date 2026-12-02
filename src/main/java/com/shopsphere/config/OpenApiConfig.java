package com.shopsphere.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI shopSphereOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ShopSphere API")
                .version("1.0.0")
                .description("Products, stock and orders with validation and clean JSON errors."));
    }
}
