package com.stockhost.dto;

/**
 * Respuesta del login: el token JWT que la app enviará en cada petición
 * y los datos básicos del usuario para mostrarlos en pantalla.
 */
public record LoginResponse(
        String token,
        String nombre,
        String rol,
        String local
) {
}
