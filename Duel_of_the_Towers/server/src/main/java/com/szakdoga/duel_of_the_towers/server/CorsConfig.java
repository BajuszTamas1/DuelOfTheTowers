package com.szakdoga.duel_of_the_towers.server;

import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@SuppressWarnings("null") CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(
                                "https://www.duelofthetowers.eu",
                                "https://ws.duelofthetowers.eu",
                                "http://ws.duelofthetowers.eu",
                                "http://127.0.0.1:8080",
                                "https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com",
                                "https://test.d238lik0rhv578.amplifyapp.com",
                                "*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
