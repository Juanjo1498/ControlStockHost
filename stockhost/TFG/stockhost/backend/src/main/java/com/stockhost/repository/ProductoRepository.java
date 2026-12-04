package com.stockhost.repository;

import com.stockhost.model.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Productos activos de un local, cargando categoría y proveedor en la misma consulta. */
    @EntityGraph(attributePaths = {"categoria", "proveedorHabitual"})
    List<Producto> findByLocalIdAndActivoTrueOrderByNombreAsc(Long localId);

    @EntityGraph(attributePaths = {"categoria", "proveedorHabitual"})
    List<Producto> findByLocalIdAndActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(Long localId, String texto);

    @EntityGraph(attributePaths = {"categoria", "proveedorHabitual"})
    Optional<Producto> findByIdAndLocalIdAndActivoTrue(Long id, Long localId);

    boolean existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(Long localId, String nombre);

    boolean existsByLocalIdAndNombreIgnoreCaseAndActivoTrueAndIdNot(Long localId, String nombre, Long id);

    boolean existsByProveedorHabitualIdAndActivoTrue(Long proveedorId);
}
