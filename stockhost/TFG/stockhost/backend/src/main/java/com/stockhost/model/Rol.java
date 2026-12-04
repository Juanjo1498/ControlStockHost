package com.stockhost.model;

/**
 * Roles de usuario de la aplicación.
 * PROPIETARIO y ENCARGADO pueden modificar el catálogo; EMPLEADO solo consulta (en el Incremento 1).
 */
public enum Rol {
    PROPIETARIO,
    ENCARGADO,
    EMPLEADO
}
