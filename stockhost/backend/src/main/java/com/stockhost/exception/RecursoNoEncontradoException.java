package com.stockhost.exception;

/** Se lanza cuando un recurso no existe o no pertenece al local del usuario (HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
