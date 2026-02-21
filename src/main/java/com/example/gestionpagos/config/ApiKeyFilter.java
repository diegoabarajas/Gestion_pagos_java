package com.example.gestionpagos.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Filtro que exige el header X-API-KEY para todas las peticiones excepto GET / y GET /health.
 * El valor esperado se inyecta desde la configuracion (variable de entorno API_KEY; no se hardcodea).
 */
@Order(1)
public class ApiKeyFilter extends OncePerRequestFilter {

    private static final String HEADER_API_KEY = "X-API-KEY";
    private static final String HEALTH_PATH = "/health";
    private static final String ROOT_PATH = "/";
    private static final String METHOD_GET = "GET";
    private static final String UNAUTHORIZED_JSON = "{\"message\":\"Unauthorized\",\"code\":401}";

    private final String expectedApiKey;

    public ApiKeyFilter(String expectedApiKey) {
        // Evita null-checks repetidos durante el filtrado.
        this.expectedApiKey = expectedApiKey != null ? expectedApiKey : "";
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (isExcludedRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String providedKey = request.getHeader(HEADER_API_KEY);
        if (providedKey == null || !providedKey.equals(expectedApiKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(UNAUTHORIZED_JSON);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isExcludedRequest(HttpServletRequest request) {
        if (!METHOD_GET.equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        // Solo endpoints de disponibilidad y discovery basico quedan abiertos.
        String uri = request.getRequestURI();
        return HEALTH_PATH.equals(uri) || ROOT_PATH.equals(uri);
    }
}
