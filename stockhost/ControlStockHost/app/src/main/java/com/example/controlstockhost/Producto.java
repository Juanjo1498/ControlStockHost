package com.example.controlstockhost;

public class Producto {
    private String nombre;
    private String categoria;
    private double precio;
    private boolean perecedero;

    public Producto(String nombre, String categoria, double precio, boolean perecedero) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.perecedero = perecedero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public boolean isPerecedero() {
        return perecedero;
    }

    @Override
    public String toString() {
        return nombre + " · " + categoria + " · " + precio + " €";
    }
}
