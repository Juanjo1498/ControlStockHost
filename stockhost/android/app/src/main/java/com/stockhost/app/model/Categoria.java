package com.stockhost.app.model;

public class Categoria {
    private Long id;
    private String nombre;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }

    /** El Spinner muestra el texto de toString(). */
    @Override
    public String toString() {
        return nombre;
    }
}
