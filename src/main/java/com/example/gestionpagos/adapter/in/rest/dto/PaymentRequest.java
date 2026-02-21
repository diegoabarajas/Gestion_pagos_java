package com.example.gestionpagos.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para POST /payments.
 * valor debe ser mayor a 0; numeroCredito es obligatorio.
 */
public class PaymentRequest {

    @NotBlank(message = "numeroCredito es obligatorio")
    private String numeroCredito;

    @NotNull(message = "valor es obligatorio")
    @Positive(message = "valor debe ser mayor a 0")
    private BigDecimal valor;

    @NotNull(message = "fecha es obligatoria")
    private LocalDate fecha;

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
}
