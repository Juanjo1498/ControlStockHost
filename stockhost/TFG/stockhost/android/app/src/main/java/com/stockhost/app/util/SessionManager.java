package com.stockhost.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.stockhost.app.model.LoginResponse;

/**
 * Guarda la sesión del usuario (token JWT, nombre, rol y local) en SharedPreferences,
 * para no tener que iniciar sesión cada vez que se abre la app.
 */
public class SessionManager {

    private static final String PREFS = "stockhost_sesion";
    private static final String TOKEN = "token";
    private static final String NOMBRE = "nombre";
    private static final String ROL = "rol";
    private static final String LOCAL = "local";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void guardar(LoginResponse r) {
        prefs.edit()
                .putString(TOKEN, r.getToken())
                .putString(NOMBRE, r.getNombre())
                .putString(ROL, r.getRol())
                .putString(LOCAL, r.getLocal())
                .apply();
    }

    public void cerrar() {
        prefs.edit().clear().apply();
    }

    public boolean haySesion() {
        return getToken() != null;
    }

    public String getToken() { return prefs.getString(TOKEN, null); }
    public String getNombre() { return prefs.getString(NOMBRE, ""); }
    public String getRol() { return prefs.getString(ROL, ""); }
    public String getLocal() { return prefs.getString(LOCAL, ""); }

    /** Solo propietario y encargado pueden crear, modificar o eliminar en el Incremento 1. */
    public boolean puedeEditar() {
        String rol = getRol();
        return "PROPIETARIO".equals(rol) || "ENCARGADO".equals(rol);
    }

    /** Rol con formato legible para mostrarlo en pantalla. */
    public String getRolLegible() {
        String rol = getRol();
        if (rol.isEmpty()) return rol;
        return rol.charAt(0) + rol.substring(1).toLowerCase();
    }
}
