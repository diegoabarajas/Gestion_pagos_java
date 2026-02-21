package com.example.gestionpagos.adapter.in.rest;

import com.example.gestionpagos.application.port.in.PaymentUseCase;
import com.example.gestionpagos.domain.Payment;
import com.example.gestionpagos.exception.DuplicatePaymentException;
import com.example.gestionpagos.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.gestionpagos.config.ApiKeyConfig;
import com.example.gestionpagos.exception.GlobalExceptionHandler;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas del adaptador REST PaymentController con MockMvc.
 * PaymentUseCase esta mockeado; GlobalExceptionHandler se importa para traducir excepciones a HTTP.
 */
@WebMvcTest(controllers = {PaymentController.class, HealthController.class})
@Import({GlobalExceptionHandler.class, ApiKeyConfig.class})
@TestPropertySource(properties = "API_KEY=test-key")
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentUseCase paymentUseCase;

    private static final String NUMERO_CREDITO = "1234";
    private static final String VALID_JSON = "{\"numeroCredito\":\"1234\",\"valor\":25000,\"fecha\":\"2026-02-19\"}";
    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String VALID_API_KEY = "test-key";

    @Nested
    @DisplayName("POST /payments")
    class CreatePayment {

        @Test
        @DisplayName("con body valido retorna 201 y el pago en el cuerpo")
        void validBody_returns201AndPaymentBody() throws Exception {
            Payment saved = new Payment(1L, NUMERO_CREDITO, new BigDecimal("25000"), LocalDate.of(2026, 2, 19));
            when(paymentUseCase.registerPayment(eq(NUMERO_CREDITO), any(BigDecimal.class), any(LocalDate.class)))
                    .thenReturn(saved);

            mockMvc.perform(post("/payments")
                            .header(API_KEY_HEADER, VALID_API_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.numeroCredito").value(NUMERO_CREDITO))
                    .andExpect(jsonPath("$.valor").value(25000))
                    .andExpect(jsonPath("$.fecha").value("2026-02-19"));
        }

        @Test
        @DisplayName("con valor cero retorna 400")
        void invalidValorZero_returns400() throws Exception {
            String json = "{\"numeroCredito\":\"1234\",\"valor\":0,\"fecha\":\"2026-02-19\"}";

            mockMvc.perform(post("/payments")
                            .header(API_KEY_HEADER, VALID_API_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("sin header X-API-KEY retorna 401")
        void withoutApiKey_returns401() throws Exception {
            mockMvc.perform(post("/payments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value(401));
        }

        @Test
        @DisplayName("con numeroCredito faltante retorna 400")
        void missingNumeroCredito_returns400() throws Exception {
            String json = "{\"valor\":25000,\"fecha\":\"2026-02-19\"}";

            mockMvc.perform(post("/payments")
                            .header(API_KEY_HEADER, VALID_API_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("cuando el use case lanza DuplicatePaymentException retorna 409")
        void duplicatePayment_returns409() throws Exception {
            when(paymentUseCase.registerPayment(eq(NUMERO_CREDITO), any(BigDecimal.class), any(LocalDate.class)))
                    .thenThrow(new DuplicatePaymentException("Ya existe un pago con el mismo numeroCredito, fecha y valor."));

            mockMvc.perform(post("/payments")
                            .header(API_KEY_HEADER, VALID_API_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value(409));
        }
    }

    @Nested
    @DisplayName("GET /payments/{numeroCredito}")
    class GetPaymentsByNumeroCredito {

        @Test
        @DisplayName("cuando hay pagos retorna 200 y lista ordenada por fecha")
        void whenPaymentsExist_returns200AndList() throws Exception {
            Payment p1 = new Payment(1L, NUMERO_CREDITO, new BigDecimal("10000"), LocalDate.of(2026, 2, 1));
            Payment p2 = new Payment(2L, NUMERO_CREDITO, new BigDecimal("15000"), LocalDate.of(2026, 2, 19));
            when(paymentUseCase.listByNumeroCredito(NUMERO_CREDITO)).thenReturn(List.of(p1, p2));

            mockMvc.perform(get("/payments/" + NUMERO_CREDITO)
                            .header(API_KEY_HEADER, VALID_API_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[1].id").value(2));
        }

        @Test
        @DisplayName("cuando no hay pagos retorna 404")
        void whenNoPayments_returns404() throws Exception {
            when(paymentUseCase.listByNumeroCredito(NUMERO_CREDITO))
                    .thenThrow(new ResourceNotFoundException("No se encontraron pagos para el credito: " + NUMERO_CREDITO));

            mockMvc.perform(get("/payments/" + NUMERO_CREDITO)
                            .header(API_KEY_HEADER, VALID_API_KEY))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value(404));
        }
    }

    @Nested
    @DisplayName("GET /health")
    class Health {

        @Test
        @DisplayName("retorna 200 y cuerpo OK")
        void returns200AndOk() throws Exception {
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("OK"));
        }
    }
}
