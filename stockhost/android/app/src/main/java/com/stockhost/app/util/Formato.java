package com.stockhost.app.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Utilidades para mostrar y leer números con formato español. */
public final class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private Formato() {
    }

    public static String euros(BigDecimal valor) {
        if (valor == null) return "";
        return NumberFormat.getCurrencyInstance(ES).format(valor);
    }

    public static String numero(BigDecimal valor) {
        if (valor == null) return "";
        return valor.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Número para rellenar un campo editable (con punto decimal, que aceptan todos los teclados numéricos). */
    public static String numeroCampo(BigDecimal valor) {
        if (valor == null) return "";
        return valor.stripTrailingZeros().toPlainString();
    }

    /** "KG" -> "kg", "UNIDAD" -> "unidad"... */
    public static String unidad(String unidad) {
        return unidad == null ? "" : unidad.toLowerCase(ES);
    }

    /**
     * Convierte el texto de un campo en número, aceptando coma o punto decimal.
     * Devuelve null si está vacío, no es un número o es negativo.
     */
    public static BigDecimal leerNumero(CharSequence texto) {
        if (texto == null) return null;
        String limpio = texto.toString().trim().replace(',', '.');
        if (limpio.isEmpty()) return null;
        try {
            BigDecimal valor = new BigDecimal(limpio);
            return valor.signum() < 0 ? null : valor;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Texto de un campo sin espacios; null si queda vacío. */
    public static String texto(CharSequence texto) {
        if (texto == null) return null;
        String t = texto.toString().trim();
        return t.isEmpty() ? null : t;
    }
}
