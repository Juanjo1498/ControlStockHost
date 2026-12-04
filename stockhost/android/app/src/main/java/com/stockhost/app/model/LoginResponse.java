package com.stockhost.app.model;

/** Respuesta del servidor al iniciar sesión. */
public class LoginResponse {
    private String token;
    private String nombre;
    private String rol;
    private String local;

    public String getToken() { return token; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public String getLocal() { return local; }
}
