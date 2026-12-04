package com.stockhost.app.model;

/**
 * Proveedor. Se usa tanto para leer del servidor como para enviar altas y modificaciones
 * (Gson no envía los campos null, así que el id no viaja al crear).
 */
public class Proveedor {
    private Long id;
    private String nombre;
    private String cif;
    private String telefono;
    private String email;
    private String personaContacto;

    public Proveedor() {
    }

    public Proveedor(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPersonaContacto() { return personaContacto; }
    public void setPersonaContacto(String personaContacto) { this.personaContacto = personaContacto; }

    @Override
    public String toString() {
        return nombre;
    }
}
