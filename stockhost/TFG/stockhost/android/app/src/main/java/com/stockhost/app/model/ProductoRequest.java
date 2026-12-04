package com.stockhost.app.model;

import java.math.BigDecimal;

/** Datos que se envían al crear o modificar un producto. */
public class ProductoRequest {
    private final String nombre;
    private final Long categoriaId;
    private final String unidad;
    private final BigDecimal precioCoste;
    private final BigDecimal stockMinimo;
    private final boolean perecedero;
    private final Long proveedorId;

    public ProductoRequest(String nombre, Long categoriaId, String unidad, BigDecimal precioCoste,
                           BigDecimal stockMinimo, boolean perecedero, Long proveedorId) {
        this.nombre = nombre;
        this.categoriaId = categoriaId;
        this.unidad = unidad;
        this.precioCoste = precioCoste;
        this.stockMinimo = stockMinimo;
        this.perecedero = perecedero;
        this.proveedorId = proveedorId;
    }
}
