package com.example.gestionpagos.adapter.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para representar un pago en la respuesta de la API.
 */
public class PaymentResponse {

    private Long id;
    private String numeroCredito;
    private BigDecimal valor;
    private LocalDate fecha;

    public PaymentResponse() {
    }

    public PaymentResponse(Long id, String numeroCredito, BigDecimal valor, LocalDate fecha) {
        this.id = id;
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
}
