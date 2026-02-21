package com.example.gestionpagos.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio Spring Data JPA para PaymentJpaEntity.
 * Usado por PaymentJpaAdapter para implementar PaymentRepositoryPort.
 */
public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, Long> {

    List<PaymentJpaEntity> findByNumeroCreditoOrderByFechaAsc(String numeroCredito);

    boolean existsByNumeroCreditoAndFechaAndValor(String numeroCredito, LocalDate fecha, BigDecimal valor);
}
