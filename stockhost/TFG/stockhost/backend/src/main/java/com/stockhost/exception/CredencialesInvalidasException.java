package com.stockhost.exception;

/** Email o contraseña incorrectos, o usuario desactivado (HTTP 401). */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Email o contraseña incorrectos");
    }
}
