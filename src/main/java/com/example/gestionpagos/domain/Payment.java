package com.example.gestionpagos.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad de dominio que representa un pago.
 * Sin dependencias de framework; las reglas de negocio (valor > 0, etc.) se aplican en el caso de uso.
 */
public class Payment {

    private Long id;
    private String numeroCredito;
    private BigDecimal valor;
    private LocalDate fecha;

    public Payment() {
    }

    public Payment(Long id, String numeroCredito, BigDecimal valor, LocalDate fecha) {
        this.id = id;
        this.numeroCredito = numeroCredito;
        this.valor = valor;
        this.fecha = fecha;
    }

    public Payment(String numeroCredito, BigDecimal valor, LocalDate fecha) {
        this.numeroCredito = numeroCredito;
        this.valor = valor;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCredito() {
        return numeroCredito;
    }

    public void setNumeroCredito(String numeroCredito) {
        this.numeroCredito = numeroCredito;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(numeroCredito, payment.numeroCredito)
                && Objects.equals(valor, payment.valor)
                && Objects.equals(fecha, payment.fecha);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroCredito, valor, fecha);
    }
}
