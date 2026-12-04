package com.stockhost.app.model;

import java.math.BigDecimal;

/** Producto tal como lo devuelve la API. */
public class Producto {
    private Long id;
    private String nombre;
    private Long categoriaId;
    private String categoriaNombre;
    private String unidad;
    private BigDecimal precioCoste;
    private BigDecimal stockMinimo;
    private boolean perecedero;
    private Long proveedorId;
    private String proveedorNombre;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Long getCategoriaId() { return categoriaId; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public String getUnidad() { return unidad; }
    public BigDecimal getPrecioCoste() { return precioCoste; }
    public BigDecimal getStockMinimo() { return stockMinimo; }
    public boolean isPerecedero() { return perecedero; }
    public Long getProveedorId() { return proveedorId; }
    public String getProveedorNombre() { return proveedorNombre; }
}
