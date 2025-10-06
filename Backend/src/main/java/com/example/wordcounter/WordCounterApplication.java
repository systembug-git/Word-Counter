package com.example.wordcounter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class WordCounterApplication {

    public static void main(String[] args) {
        SpringApplication.run(WordCounterApplication.class, args);
    }

    /**
     * This Bean is CRITICAL for the frontend to communicate with the backend.
     * It configures Cross-Origin Resource Sharing (CORS) to allow requests
     * from any origin (*), which is suitable for development.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // Allows all API endpoints under /api/ to be called from any frontend URL.
                registry.addMapping("/api/**")
                        .allowedOrigins("*") // Allows any domain to make requests.
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS"); // Specifies allowed HTTP methods.
            }
        };
    }
}

