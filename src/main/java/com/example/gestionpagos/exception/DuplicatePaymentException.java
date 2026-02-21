package com.example.gestionpagos.exception;

/**
 * Se lanza cuando se intenta registrar un pago duplicado (mismo numeroCredito, fecha y valor).
 * El adaptador REST la traducira a HTTP 409 Conflict.
 */
public class DuplicatePaymentException extends RuntimeException {

    public DuplicatePaymentException(String message) {
        super(message);
    }
}
