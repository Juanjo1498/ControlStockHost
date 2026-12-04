package com.stockhost.config;

import com.stockhost.model.*;
import com.stockhost.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga datos de demostración la primera vez que arranca el servidor
 * (solo si no hay usuarios en la base de datos).
 *
 * Usuarios creados (contraseña "demo1234"):
 *   propietario@stockhost.es  -> PROPIETARIO
 *   encargado@stockhost.es    -> ENCARGADO
 *   empleado@stockhost.es     -> EMPLEADO
 */
@Component
@ConditionalOnProperty(name = "stockhost.demo-data", havingValue = "true")
public class DatosDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);
    private static final String PASSWORD_DEMO = "demo1234";

    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosDemo(LocalRepository localRepository, UsuarioRepository usuarioRepository,
                     CategoriaRepository categoriaRepository, ProveedorRepository proveedorRepository,
                     ProductoRepository productoRepository, PasswordEncoder passwordEncoder) {
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        log.info("Base de datos vacía: cargando datos de demostración");

        Local local = localRepository.save(new Local("Bar La Plaza", "Plaza Mayor 1"));

        String hash = passwordEncoder.encode(PASSWORD_DEMO);
        usuarioRepository.saveAll(List.of(
                new Usuario("Juanjo Martínez", "propietario@stockhost.es", hash, Rol.PROPIETARIO, local),
                new Usuario("Laura Gómez", "encargado@stockhost.es", hash, Rol.ENCARGADO, local),
                new Usuario("Pablo Ruiz", "empleado@stockhost.es", hash, Rol.EMPLEADO, local)
        ));

        Map<String, Categoria> cat = new HashMap<>();
        for (String nombre : List.of("Bebidas", "Carnes", "Congelados", "Frutas y verduras",
                "Lácteos y huevos", "Limpieza", "Pescados y mariscos", "Secos y conservas")) {
            cat.put(nombre, categoriaRepository.save(new Categoria(nombre)));
        }

        Proveedor bebidas = proveedor("Distribuciones Levante", "B12345678", "965000111",
                "pedidos@levante.example", "Antonio", local);
        Proveedor frescos = proveedor("Frescos del Mercado", "B87654321", "965000222",
                "info@frescos.example", "María", local);

        productoRepository.saveAll(List.of(
                producto("Cerveza barril 30 L", cat.get("Bebidas"), Unidad.BARRIL, "68.50", "2", false, bebidas, local),
                producto("Agua mineral 50 cl", cat.get("Bebidas"), Unidad.CAJA, "4.20", "3", false, bebidas, local),
                producto("Lomo de cerdo", cat.get("Carnes"), Unidad.KG, "7.90", "4", true, frescos, local),
                producto("Leche entera", cat.get("Lácteos y huevos"), Unidad.LITRO, "0.95", "12", true, frescos, local),
                producto("Huevos camperos (docena)", cat.get("Lácteos y huevos"), Unidad.UNIDAD, "3.10", "5", true, frescos, local),
                producto("Tomate pera", cat.get("Frutas y verduras"), Unidad.KG, "1.60", "5", true, frescos, local),
                producto("Aceite de oliva virgen extra 5 L", cat.get("Secos y conservas"), Unidad.UNIDAD, "38.00", "1", false, null, local)
        ));
    }

    private Proveedor proveedor(String nombre, String cif, String tel, String email, String contacto, Local local) {
        Proveedor p = new Proveedor();
        p.setNombre(nombre);
        p.setCif(cif);
        p.setTelefono(tel);
        p.setEmail(email);
        p.setPersonaContacto(contacto);
        p.setLocal(local);
        return proveedorRepository.save(p);
    }

    private Producto producto(String nombre, Categoria c, Unidad u, String precio, String minimo,
                              boolean perecedero, Proveedor prov, Local local) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setCategoria(c);
        p.setUnidad(u);
        p.setPrecioCoste(new BigDecimal(precio));
        p.setStockMinimo(new BigDecimal(minimo));
        p.setPerecedero(perecedero);
        p.setProveedorHabitual(prov);
        p.setLocal(local);
        return p;
    }
}
