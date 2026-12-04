package com.stockhost.service;

import com.stockhost.dto.ProveedorRequest;
import com.stockhost.exception.ReglaNegocioException;
import com.stockhost.model.Local;
import com.stockhost.model.Proveedor;
import com.stockhost.model.Rol;
import com.stockhost.model.Usuario;
import com.stockhost.repository.ProductoRepository;
import com.stockhost.repository.ProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProveedorService proveedorService;

    private Usuario encargado;

    @BeforeEach
    void preparar() {
        Local local = new Local("Bar La Plaza", "Plaza Mayor 1");
        local.setId(1L);
        encargado = new Usuario("Laura", "encargado@stockhost.es", "hash", Rol.ENCARGADO, local);
    }

    @Test
    @DisplayName("Los campos opcionales vacíos se guardan como null")
    void crearConCamposVacios() {
        when(proveedorRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Frescos")).thenReturn(false);
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        var resultado = proveedorService.crear(new ProveedorRequest("Frescos", "", "  ", null, ""), encargado);

        assertEquals("Frescos", resultado.nombre());
        assertNull(resultado.cif());
        assertNull(resultado.telefono());
        assertNull(resultado.personaContacto());
    }

    @Test
    @DisplayName("No se puede crear un proveedor con un nombre repetido")
    void crearDuplicado() {
        when(proveedorRepository.existsByLocalIdAndNombreIgnoreCaseAndActivoTrue(1L, "Frescos")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> proveedorService.crear(new ProveedorRequest("Frescos", null, null, null, null), encargado));
    }

    @Test
    @DisplayName("No se puede eliminar un proveedor asignado a productos")
    void eliminarConProductosAsignados() {
        Proveedor p = new Proveedor();
        p.setId(3L);
        when(proveedorRepository.findByIdAndLocalIdAndActivoTrue(3L, 1L)).thenReturn(Optional.of(p));
        when(productoRepository.existsByProveedorHabitualIdAndActivoTrue(3L)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> proveedorService.eliminar(3L, encargado));
        assertTrue(p.isActivo());
    }
}
