package com.stockhost.model;

import jakarta.persistence.*;

/**
 * Local de hostelería (bar, restaurante...).
 * En el Incremento 1 solo hay un local, pero todos los datos se asocian a él
 * para que la ampliación a varios locales no obligue a rehacer el modelo.
 */
@Entity
@Table(name = "local")
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 200)
    private String direccion;

    protected Local() {
    }

    public Local(String nombre, String direccion) {
        this.nombre = nombre;
        this.direccion = direccion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
