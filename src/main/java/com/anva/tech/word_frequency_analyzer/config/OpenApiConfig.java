package com.anva.tech.word_frequency_analyzer.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Word Frequency Analyzer API")
                        .version("1.0.0")
                        .description("APIs to analyze word frequencies in text inputs."));
    }
}