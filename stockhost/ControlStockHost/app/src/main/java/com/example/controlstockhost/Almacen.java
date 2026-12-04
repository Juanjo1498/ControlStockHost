package com.example.controlstockhost;

import java.util.ArrayList;
import java.util.List;

public class Almacen {
    private static final List<Producto> productos = new ArrayList<>();
    public static int getProductos;

    static {
        productos.add(new Producto("Leche entera", "Lácteos", 0.95, true));
        productos.add(new Producto("Tomate pera", "Verduras", 1.60, true));
        productos.add(new Producto("Agua mineral 50 cl", "Bebidas", 0.60, false));
    }

    public static List<Producto> getProductos() {
        return productos;
    }

    public static void anadir(Producto producto) {
        productos.add(producto);
    }
}
