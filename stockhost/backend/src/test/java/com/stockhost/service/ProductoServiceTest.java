package com.stockhost.service;

import com.stockhost.dto.ProductoRequest;
import com.stockhost.dto.ProductoResponse;
import com.stockhost.exception.RecursoNoEncontradoException;
import com.stockhost.exception.ReglaNegocioException;
import com.stockhost.model.*;
import com.stockhost.repository.CategoriaRepository;
import com.stockhost.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de las reglas de negocio del catálogo de productos.
 * Se simulan los repositorios con Mockito, así que no necesitan base de datos.
 */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProveedorService proveedorService;

    @InjectMocks
    private ProductoService productoService;

    private Local local;
    private Usuario encargado;
    private Categoria bebidas;

    @BeforeEach
    void preparar() {
        local = new Local("Bar La Plaza", "Plaza Mayor 1");
        local.setId(1L);
        encargado = new Usuario("Laura", "encargado@stockhost.es", "hash", Rol.ENCARGADO, local);
        bebidas = new Categoria("Bebidas");
        bebidas.setId(10L);
    }

    private ProductoRequest peticion(String nombre, Long proveedorId) {
        return new ProductoRequest(nombre, 10L, Unidad.CAJA, new BigDecimal("4.20"),
                new BigDecimal("3"), false, proveedorId);
    }

    @Test
    @DisplayName("Crear un producto válido lo guarda en el local del usuario y limpia espacios del nombre")
    void crearProductoValido() {
        when(productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Agua mineral")).thenReturn(false);
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(bebidas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        ProductoResponse resultado = productoService.crear(peticion("  Agua mineral  ", null), encargado);

        assertEquals(99L, resultado.id());
        assertEquals("Agua mineral", resultado.nombre());
        assertEquals("Bebidas", resultado.categoriaNombre());
        assertEquals("CAJA", resultado.unidad());
        assertNull(resultado.proveedorId());

        ArgumentCaptor<Producto> guardado = ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(guardado.capture());
        assertSame(local, guardado.getValue().getLocal());
        assertTrue(guardado.getValue().isActivo());
    }

    @Test
    @DisplayName("No se puede crear un producto con un nombre que ya existe en el local")
    void crearProductoDuplicado() {
        when(productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Agua mineral")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> productoService.crear(peticion("Agua mineral", null), encargado));
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear un producto con una categoría inexistente devuelve 'no encontrado'")
    void crearConCategoriaInexistente() {
        when(productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Agua mineral")).thenReturn(false);
        when(categoriaRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> productoService.crear(peticion("Agua mineral", null), encargado));
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Al indicar proveedor, se asigna el proveedor del local")
    void crearConProveedor() {
        Proveedor prov = new Proveedor();
        prov.setId(7L);
        prov.setNombre("Distribuciones Levante");
        when(productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Agua mineral")).thenReturn(false);
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(bebidas));
        when(proveedorService.buscar(7L, encargado)).thenReturn(prov);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse resultado = productoService.crear(peticion("Agua mineral", 7L), encargado);

        assertEquals(7L, resultado.proveedorId());
        assertEquals("Distribuciones Levante", resultado.proveedorNombre());
    }

    @Test
    @DisplayName("Un producto de otro local no se encuentra")
    void obtenerProductoDeOtroLocal() {
        when(productoRepository.findByIdAndLocalIdAndActivoTrue(5L, 1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> productoService.obtener(5L, encargado));
    }

    @Test
    @DisplayName("Eliminar un producto hace una baja lógica (activo = false)")
    void eliminarHaceBajaLogica() {
        Producto p = new Producto();
        p.setId(5L);
        when(productoRepository.findByIdAndLocalIdAndActivoTrue(5L, 1L)).thenReturn(Optional.of(p));

        productoService.eliminar(5L, encargado);

        assertFalse(p.isActivo());
        verify(productoRepository).save(p);
        verify(productoRepository, never()).delete(any());
    }
}
