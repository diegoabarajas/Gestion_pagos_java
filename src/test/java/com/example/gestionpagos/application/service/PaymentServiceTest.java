package com.example.gestionpagos.application.service;

import com.example.gestionpagos.application.port.out.PaymentRepositoryPort;
import com.example.gestionpagos.domain.Payment;
import com.example.gestionpagos.exception.DuplicatePaymentException;
import com.example.gestionpagos.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del caso de uso PaymentService.
 * Se usa PaymentRepositoryPort mockeado; no hay acceso a base de datos.
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepositoryPort repository;

    @InjectMocks
    private PaymentService paymentService;

    private static final String NUMERO_CREDITO = "1234";
    private static final BigDecimal VALOR = new BigDecimal("25000");
    private static final LocalDate FECHA = LocalDate.of(2026, 2, 19);

    @Nested
    @DisplayName("registerPayment")
    class RegisterPayment {

        @Test
        @DisplayName("cuando el pago es valido retorna el pago guardado con id")
        void validPayment_returnsSavedPaymentWithId() {
            Payment saved = new Payment(1L, NUMERO_CREDITO, VALOR, FECHA);
            when(repository.existsByNumeroCreditoAndFechaAndValor(NUMERO_CREDITO, FECHA, VALOR)).thenReturn(false);
            when(repository.save(any(Payment.class))).thenReturn(saved);

            Payment result = paymentService.registerPayment(NUMERO_CREDITO, VALOR, FECHA);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getNumeroCredito()).isEqualTo(NUMERO_CREDITO);
            assertThat(result.getValor()).isEqualByComparingTo(VALOR);
            assertThat(result.getFecha()).isEqualTo(FECHA);
            verify(repository).save(any(Payment.class));
        }

        @Test
        @DisplayName("cuando ya existe el mismo pago (idempotencia) lanza DuplicatePaymentException")
        void duplicatePayment_throwsDuplicatePaymentException() {
            when(repository.existsByNumeroCreditoAndFechaAndValor(NUMERO_CREDITO, FECHA, VALOR)).thenReturn(true);

            assertThatThrownBy(() -> paymentService.registerPayment(NUMERO_CREDITO, VALOR, FECHA))
                    .isInstanceOf(DuplicatePaymentException.class)
                    .hasMessageContaining("Ya existe un pago");

            verify(repository, never()).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("listByNumeroCredito")
    class ListByNumeroCredito {

        @Test
        @DisplayName("cuando hay pagos retorna la lista ordenada por fecha")
        void whenPaymentsExist_returnsListOrderedByFecha() {
            Payment p1 = new Payment(1L, NUMERO_CREDITO, new BigDecimal("10000"), LocalDate.of(2026, 2, 1));
            Payment p2 = new Payment(2L, NUMERO_CREDITO, new BigDecimal("15000"), LocalDate.of(2026, 2, 19));
            when(repository.findByNumeroCreditoOrderByFechaAsc(NUMERO_CREDITO)).thenReturn(List.of(p1, p2));

            List<Payment> result = paymentService.listByNumeroCredito(NUMERO_CREDITO);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getFecha()).isBefore(result.get(1).getFecha());
            assertThat(result.get(0).getId()).isEqualTo(1L);
            assertThat(result.get(1).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("cuando no hay pagos para el credito lanza ResourceNotFoundException")
        void whenNoPayments_throwsResourceNotFoundException() {
            when(repository.findByNumeroCreditoOrderByFechaAsc(NUMERO_CREDITO)).thenReturn(Collections.emptyList());

            assertThatThrownBy(() -> paymentService.listByNumeroCredito(NUMERO_CREDITO))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("No se encontraron pagos");
        }
    }
}
