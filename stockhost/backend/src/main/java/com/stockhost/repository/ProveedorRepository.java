package com.stockhost.repository;

import com.stockhost.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findByLocalIdAndActivoTrueOrderByNombreAsc(Long localId);

    Optional<Proveedor> findByIdAndLocalIdAndActivoTrue(Long id, Long localId);

    boolean existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(Long localId, String nombre);

    boolean existsByLocalIdAndNombreIgnoreCaseAndActivoTrueAndIdNot(Long localId, String nombre, Long id);
}
