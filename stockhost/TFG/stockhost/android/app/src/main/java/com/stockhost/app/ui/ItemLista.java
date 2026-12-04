package com.stockhost.app.ui;

/**
 * Fila genérica de un listado (título, subtítulo y etiqueta opcional).
 * Permite reutilizar el mismo adaptador para productos y proveedores.
 */
public class ItemLista {
    final long id;
    final String titulo;
    final String subtitulo;
    final String etiqueta;

    public ItemLista(long id, String titulo, String subtitulo, String etiqueta) {
        this.id = id;
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.etiqueta = etiqueta;
    }
}
