package com.example.gestionpagos.exception;

/**
 * Cuerpo JSON de las respuestas de error de la API.
 * No incluye stack trace para no exponer detalles internos al cliente.
 */
public class ErrorResponse {

    private final String message;
    private final int code;

    public ErrorResponse(String message, int code) {
        this.message = message;
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public int getCode() {
        return code;
    }
}
