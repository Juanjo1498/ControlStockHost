package com.stockhost;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Punto de entrada del servidor StockHost.
 * Arranca la API REST en http://localhost:8080
 *
 * Se excluye el usuario en memoria que Spring Security crea por defecto,
 * porque la autenticación se hace con los usuarios de la base de datos y tokens JWT.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class StockHostApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockHostApplication.class, args);
    }
}
