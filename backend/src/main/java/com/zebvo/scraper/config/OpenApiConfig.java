package com.zebvo.scraper.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Social Media Scraper Dashboard API")
                .version("1.0.0")
                .description("Local APIs for passport-related social media collection, NLP, filtering, export, and translation."));
    }
}
