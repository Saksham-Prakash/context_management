package com.sksm.chatbot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // Allow specific origins (your frontend)
        corsConfiguration.addAllowedOrigin("http://localhost:5173"); // Vite dev server
        corsConfiguration.addAllowedOrigin("http://localhost:3000"); // React dev server alternative
        corsConfiguration.addAllowedOrigin("http://127.0.0.1:5173"); // Alternative localhost

        // Allow all HTTP methods
        corsConfiguration.addAllowedMethod("GET");
        corsConfiguration.addAllowedMethod("POST");
        corsConfiguration.addAllowedMethod("PUT");
        corsConfiguration.addAllowedMethod("DELETE");
        corsConfiguration.addAllowedMethod("OPTIONS");
        corsConfiguration.addAllowedMethod("PATCH");

        // Allow all headers
        corsConfiguration.addAllowedHeader("*");

        // Allow credentials (if needed for authentication)
        corsConfiguration.setAllowCredentials(true);

        // How long the browser should cache preflight requests (in seconds)
        corsConfiguration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);

        return new CorsFilter(source);
    }
}
