package com.example.gestionpagos.application.port.in;

import com.example.gestionpagos.domain.Payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Puerto de entrada: caso de uso de pagos.
 * Define las operaciones que la aplicacion expone (registrar pago, listar por credito).
 */
public interface PaymentUseCase {

    /**
     * Registra un pago. Lanza DuplicatePaymentException si ya existe uno igual (idempotencia).
     */
    Payment registerPayment(String numeroCredito, BigDecimal valor, LocalDate fecha);

    /**
     * Lista los pagos de un credito ordenados por fecha ascendente.
     * Lanza ResourceNotFoundException si no hay ningun pago para ese credito.
     */
    List<Payment> listByNumeroCredito(String numeroCredito);
}
