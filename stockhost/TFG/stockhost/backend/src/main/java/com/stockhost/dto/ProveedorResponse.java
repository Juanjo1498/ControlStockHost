package com.stockhost.dto;

import com.stockhost.model.Proveedor;

public record ProveedorResponse(
        Long id,
        String nombre,
        String cif,
        String telefono,
        String email,
        String personaContacto
) {

    public static ProveedorResponse from(Proveedor p) {
        return new ProveedorResponse(p.getId(), p.getNombre(), p.getCif(),
                p.getTelefono(), p.getEmail(), p.getPersonaContacto());
    }
}
