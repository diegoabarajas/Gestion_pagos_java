package com.example.gestionpagos.application.service;

import com.example.gestionpagos.application.port.in.PaymentUseCase;
import com.example.gestionpagos.application.port.out.PaymentRepositoryPort;
import com.example.gestionpagos.domain.Payment;
import com.example.gestionpagos.exception.DuplicatePaymentException;
import com.example.gestionpagos.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Caso de uso: implementa PaymentUseCase.
 * Aplica idempotencia (numeroCredito + fecha + valor) y delega la persistencia en el puerto de salida.
 */
@Service
public class PaymentService implements PaymentUseCase {

    private final PaymentRepositoryPort repository;

    public PaymentService(PaymentRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Payment registerPayment(String numeroCredito, BigDecimal valor, LocalDate fecha) {
        // Idempotencia funcional: si llega exactamente el mismo pago, se rechaza con 409.
        if (repository.existsByNumeroCreditoAndFechaAndValor(numeroCredito, fecha, valor)) {
            throw new DuplicatePaymentException(
                    "Ya existe un pago con el mismo numeroCredito, fecha y valor.");
        }
        Payment payment = new Payment(numeroCredito, valor, fecha);
        return repository.save(payment);
    }

    @Override
    public List<Payment> listByNumeroCredito(String numeroCredito) {
        List<Payment> list = repository.findByNumeroCreditoOrderByFechaAsc(numeroCredito);
        // Por contrato de API, "sin datos" se trata como recurso no encontrado.
        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron pagos para el credito: " + numeroCredito);
        }
        return list;
    }
}
