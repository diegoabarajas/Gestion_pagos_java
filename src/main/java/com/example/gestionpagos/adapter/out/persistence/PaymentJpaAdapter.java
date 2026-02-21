package com.example.gestionpagos.adapter.out.persistence;

import com.example.gestionpagos.application.port.out.PaymentRepositoryPort;
import com.example.gestionpagos.domain.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Adaptador de persistencia: implementa PaymentRepositoryPort usando JPA.
 * Convierte entre entidades de dominio (Payment) y entidades JPA (PaymentJpaEntity).
 */
@Component
public class PaymentJpaAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository jpaRepository;

    public PaymentJpaAdapter(PaymentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentJpaEntity entity = toJpaEntity(payment);
        PaymentJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Payment> findByNumeroCreditoOrderByFechaAsc(String numeroCredito) {
        return jpaRepository.findByNumeroCreditoOrderByFechaAsc(numeroCredito).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByNumeroCreditoAndFechaAndValor(String numeroCredito, LocalDate fecha, BigDecimal valor) {
        return jpaRepository.existsByNumeroCreditoAndFechaAndValor(numeroCredito, fecha, valor);
    }

    private PaymentJpaEntity toJpaEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.getId());
        entity.setNumeroCredito(payment.getNumeroCredito());
        entity.setValor(payment.getValor());
        entity.setFecha(payment.getFecha());
        return entity;
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        return new Payment(
                entity.getId(),
                entity.getNumeroCredito(),
                entity.getValor(),
                entity.getFecha()
        );
    }
}
