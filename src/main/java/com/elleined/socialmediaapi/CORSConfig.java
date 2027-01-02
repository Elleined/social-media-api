package com.elleined.socialmediaapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class CORSConfig implements WebMvcConfigurer {

    private final List<String> allowedOrigins;
    private final List<String> allowedMethods;

    public CORSConfig(
            @Value("${allowed-origins:}") List<String> allowedOrigins,
            @Value("${allowed-methods:}") List<String> allowedMethods
    ) {
        this.allowedOrigins = allowedOrigins;
        this.allowedMethods = allowedMethods;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(this.allowedOrigins.toArray(String[]::new))
                .allowedMethods(this.allowedMethods.toArray(String[]::new))
                .maxAge(3600);
    }
}
