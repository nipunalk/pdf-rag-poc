package com.ai.poc.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
    GeminiProperties.class,
    RagProperties.class,
    PdfProperties.class
})
public class AppConfig {
    // This class is now just a marker for Spring configuration
    // All actual configuration is handled by Spring Boot and the Properties classes
}
