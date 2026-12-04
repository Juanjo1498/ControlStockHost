package com.stockhost.dto;

import com.stockhost.model.Producto;
import com.stockhost.model.Proveedor;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        Long categoriaId,
        String categoriaNombre,
        String unidad,
        BigDecimal precioCoste,
        BigDecimal stockMinimo,
        boolean perecedero,
        Long proveedorId,
        String proveedorNombre
) {

    public static ProductoResponse from(Producto p) {
        Proveedor prov = p.getProveedorHabitual();
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getUnidad().name(),
                p.getPrecioCoste(),
                p.getStockMinimo(),
                p.isPerecedero(),
                prov != null ? prov.getId() : null,
                prov != null ? prov.getNombre() : null
        );
    }
}
