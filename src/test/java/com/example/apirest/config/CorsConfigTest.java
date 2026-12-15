package com.example.apirest.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CorsConfigTest {

    @Test
    void corsConfigurerRegistersExpectedApiCorsPolicy() {
        WebMvcConfigurer configurer = new CorsConfig().corsConfigurer();
        TestCorsRegistry registry = new TestCorsRegistry();

        configurer.addCorsMappings(registry);

        Map<String, CorsConfiguration> configurations = registry.configurations();
        CorsConfiguration apiCors = configurations.get("/api/**");

        assertNotNull(apiCors);
        assertEquals(List.of("http://localhost:5173"), apiCors.getAllowedOrigins());
        assertEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"),
                apiCors.getAllowedMethods());
        assertEquals(List.of("*"), apiCors.getAllowedHeaders());
    }

    private static class TestCorsRegistry extends CorsRegistry {
        private Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }
}
