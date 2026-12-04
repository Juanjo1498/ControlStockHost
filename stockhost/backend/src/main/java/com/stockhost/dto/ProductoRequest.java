package com.stockhost.dto;

import com.stockhost.model.Unidad;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotNull(message = "La unidad es obligatoria")
        Unidad unidad,

        @NotNull(message = "El precio de coste es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio de coste no puede ser negativo")
        BigDecimal precioCoste,

        @NotNull(message = "El stock mínimo es obligatorio")
        @DecimalMin(value = "0.0", message = "El stock mínimo no puede ser negativo")
        BigDecimal stockMinimo,

        boolean perecedero,

        /* Opcional */
        Long proveedorId
) {
}
