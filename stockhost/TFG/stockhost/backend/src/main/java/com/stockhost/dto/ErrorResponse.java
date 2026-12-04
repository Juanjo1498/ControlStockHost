package com.stockhost.dto;

import java.util.List;

/**
 * Formato común de los errores que devuelve la API.
 * La app Android muestra el campo "mensaje" al usuario.
 */
public record ErrorResponse(String mensaje, List<String> detalles) {

    public ErrorResponse(String mensaje) {
        this(mensaje, List.of());
    }
}
