package com.stockhost.exception;

/** Se lanza cuando una operación incumple una regla de negocio, p. ej. un nombre duplicado (HTTP 409). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
