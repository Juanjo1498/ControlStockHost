package com.stockhost.service;

import com.stockhost.dto.ProductoRequest;
import com.stockhost.dto.ProductoResponse;
import com.stockhost.exception.RecursoNoEncontradoException;
import com.stockhost.exception.ReglaNegocioException;
import com.stockhost.model.Categoria;
import com.stockhost.model.Producto;
import com.stockhost.model.Usuario;
import com.stockhost.repository.CategoriaRepository;
import com.stockhost.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio del catálogo de productos.
 * Reglas:
 * - El nombre no se puede repetir dentro del mismo local.
 * - La categoría debe existir y el proveedor (si se indica) debe ser del mismo local.
 * - Un usuario solo ve y modifica productos de su local.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorService proveedorService;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                           ProveedorService proveedorService) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorService = proveedorService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Usuario usuario, String texto) {
        Long localId = localId(usuario);
        List<Producto> productos = (texto == null || texto.isBlank())
                ? productoRepository.findByLocalIdAndActivoTrueOrderByNombreAsc(localId)
                : productoRepository.findByLocalIdAndActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(localId, texto.trim());
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id, Usuario usuario) {
        return ProductoResponse.from(buscar(id, usuario));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req, Usuario usuario) {
        String nombre = req.nombre().trim();
        if (productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(localId(usuario), nombre)) {
            throw new ReglaNegocioException("Ya existe un producto con el nombre " + nombre);
        }
        Producto p = new Producto();
        p.setLocal(usuario.getLocal());
        copiarDatos(req, p, usuario);
        return ProductoResponse.from(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req, Usuario usuario) {
        Producto p = buscar(id, usuario);
        String nombre = req.nombre().trim();
        if (productoRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrueAndIdNot(localId(usuario), nombre, id)) {
            throw new ReglaNegocioException("Ya existe un producto con el nombre " + nombre);
        }
        copiarDatos(req, p, usuario);
        return ProductoResponse.from(productoRepository.save(p));
    }

    /** Baja lógica: el producto deja de aparecer pero se conserva para el histórico. */
    @Transactional
    public void eliminar(Long id, Usuario usuario) {
        Producto p = buscar(id, usuario);
        p.setActivo(false);
        productoRepository.save(p);
    }

    private Producto buscar(Long id, Usuario usuario) {
        return productoRepository.findByIdAndLocalIdAndActivoTrue(id, localId(usuario))
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private void copiarDatos(ProductoRequest req, Producto p, Usuario usuario) {
        Categoria categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));

        p.setNombre(req.nombre().trim());
        p.setCategoria(categoria);
        p.setUnidad(req.unidad());
        p.setPrecioCoste(req.precioCoste());
        p.setStockMinimo(req.stockMinimo());
        p.setPerecedero(req.perecedero());
        p.setProveedorHabitual(req.proveedorId() == null ? null : proveedorService.buscar(req.proveedorId(), usuario));
    }

    private static Long localId(Usuario usuario) {
        return usuario.getLocal().getId();
    }
}
