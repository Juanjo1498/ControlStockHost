package com.stockhost.security;

import com.stockhost.model.Local;
import com.stockhost.model.Rol;
import com.stockhost.model.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-pruebas-de-al-menos-treinta-y-dos-caracteres";

    private Usuario usuario() {
        Local local = new Local("Bar La Plaza", null);
        local.setId(1L);
        return new Usuario("Laura", "encargado@stockhost.es", "hash", Rol.ENCARGADO, local);
    }

    @Test
    @DisplayName("Un token generado se valida y devuelve el email del usuario")
    void generarYValidar() {
        JwtService jwt = new JwtService(SECRETO, 60);
        String token = jwt.generarToken(usuario());

        assertEquals("encargado@stockhost.es", jwt.extraerEmail(token));
    }

    @Test
    @DisplayName("Un token firmado con otra clave se rechaza")
    void tokenConOtraClave() {
        String token = new JwtService("otra-clave-distinta-de-al-menos-treinta-y-dos-caracteres", 60)
                .generarToken(usuario());

        assertThrows(JwtException.class, () -> new JwtService(SECRETO, 60).extraerEmail(token));
    }

    @Test
    @DisplayName("Un token caducado se rechaza")
    void tokenCaducado() {
        JwtService jwt = new JwtService(SECRETO, -1);
        String token = jwt.generarToken(usuario());

        assertThrows(JwtException.class, () -> jwt.extraerEmail(token));
    }
}
