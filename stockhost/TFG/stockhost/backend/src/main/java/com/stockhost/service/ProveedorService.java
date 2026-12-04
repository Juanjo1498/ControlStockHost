package com.stockhost.service;

import com.stockhost.dto.ProveedorRequest;
import com.stockhost.dto.ProveedorResponse;
import com.stockhost.exception.RecursoNoEncontradoException;
import com.stockhost.exception.ReglaNegocioException;
import com.stockhost.model.Proveedor;
import com.stockhost.model.Usuario;
import com.stockhost.repository.ProductoRepository;
import com.stockhost.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio de proveedores.
 * Todas las operaciones se limitan al local del usuario que hace la petición.
 */
@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;

    public ProveedorService(ProveedorRepository proveedorRepository, ProductoRepository productoRepository) {
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponse> listar(Usuario usuario) {
        return proveedorRepository.findByLocalIdAndActivoTrueOrderByNombreAsc(localId(usuario)).stream()
                .map(ProveedorResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponse obtener(Long id, Usuario usuario) {
        return ProveedorResponse.from(buscar(id, usuario));
    }

    @Transactional
    public ProveedorResponse crear(ProveedorRequest req, Usuario usuario) {
        String nombre = req.nombre().trim();
        if (proveedorRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(localId(usuario), nombre)) {
            throw new ReglaNegocioException("Ya existe un proveedor con el nombre " + nombre);
        }
        Proveedor p = new Proveedor();
        p.setLocal(usuario.getLocal());
        copiarDatos(req, p);
        return ProveedorResponse.from(proveedorRepository.save(p));
    }

    @Transactional
    public ProveedorResponse actualizar(Long id, ProveedorRequest req, Usuario usuario) {
        Proveedor p = buscar(id, usuario);
        String nombre = req.nombre().trim();
        if (proveedorRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrueAndIdNot(localId(usuario), nombre, id)) {
            throw new ReglaNegocioException("Ya existe un proveedor con el nombre " + nombre);
        }
        copiarDatos(req, p);
        return ProveedorResponse.from(proveedorRepository.save(p));
    }

    /** Baja lógica. No se permite si algún producto activo lo tiene como proveedor habitual. */
    @Transactional
    public void eliminar(Long id, Usuario usuario) {
        Proveedor p = buscar(id, usuario);
        if (productoRepository.existsByProveedorHabitualIdAndActivoTrue(id)) {
            throw new ReglaNegocioException("No se puede eliminar: hay productos que tienen este proveedor asignado");
        }
        p.setActivo(false);
        proveedorRepository.save(p);
    }

    /** Busca un proveedor activo del local del usuario (lo usa también ProductoService). */
    @Transactional(readOnly = true)
    public Proveedor buscar(Long id, Usuario usuario) {
        return proveedorRepository.findByIdAndLocalIdAndActivoTrue(id, localId(usuario))
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado"));
    }

    private void copiarDatos(ProveedorRequest req, Proveedor p) {
        p.setNombre(req.nombre().trim());
        p.setCif(vacioANull(req.cif()));
        p.setTelefono(vacioANull(req.telefono()));
        p.setEmail(vacioANull(req.email()));
        p.setPersonaContacto(vacioANull(req.personaContacto()));
    }

    private static String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static Long localId(Usuario usuario) {
        return usuario.getLocal().getId();
    }
}
