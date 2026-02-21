package com.example.gestionpagos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el filtro de API Key con el valor inyectado desde la variable de entorno API_KEY.
 */
@Configuration
public class ApiKeyConfig {

    @Bean
    public ApiKeyFilter apiKeyFilter(@Value("${API_KEY:}") String apiKey) {
        return new ApiKeyFilter(apiKey);
    }
}
