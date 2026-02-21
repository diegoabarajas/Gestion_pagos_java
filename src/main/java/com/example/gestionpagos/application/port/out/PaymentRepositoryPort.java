package com.example.gestionpagos.application.port.out;

import com.example.gestionpagos.domain.Payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Puerto de salida para la persistencia de pagos.
 * La aplicacion depende de esta interfaz; la implementacion concreta (adaptador JPA) se inyecta en tiempo de ejecucion.
 */
public interface PaymentRepositoryPort {

    /**
     * Persiste un pago y devuelve la entidad con el id asignado.
     */
    Payment save(Payment payment);

    /**
     * Busca todos los pagos de un credito ordenados por fecha ascendente.
     */
    List<Payment> findByNumeroCreditoOrderByFechaAsc(String numeroCredito);

    /**
     * Indica si ya existe un pago con el mismo numeroCredito, fecha y valor (idempotencia).
     */
    boolean existsByNumeroCreditoAndFechaAndValor(String numeroCredito, LocalDate fecha, BigDecimal valor);
}
