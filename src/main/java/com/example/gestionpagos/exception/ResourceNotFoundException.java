package com.example.gestionpagos.exception;

/**
 * Se lanza cuando no se encuentra el recurso solicitado (ej.: no hay pagos para un credito).
 * El adaptador REST la traducira a HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
