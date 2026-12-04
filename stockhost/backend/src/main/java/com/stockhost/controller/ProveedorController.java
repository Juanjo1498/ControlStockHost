package com.stockhost.controller;

import com.stockhost.dto.ProveedorRequest;
import com.stockhost.dto.ProveedorResponse;
import com.stockhost.model.Usuario;
import com.stockhost.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    /** GET /api/proveedores */
    @GetMapping
    public List<ProveedorResponse> listar(@AuthenticationPrincipal Usuario usuario) {
        return proveedorService.listar(usuario);
    }

    /** GET /api/proveedores/{id} */
    @GetMapping("/{id}")
    public ProveedorResponse obtener(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return proveedorService.obtener(id, usuario);
    }

    /** POST /api/proveedores */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponse crear(@Valid @RequestBody ProveedorRequest req, @AuthenticationPrincipal Usuario usuario) {
        return proveedorService.crear(req, usuario);
    }

    /** PUT /api/proveedores/{id} */
    @PutMapping("/{id}")
    public ProveedorResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorRequest req,
                                        @AuthenticationPrincipal Usuario usuario) {
        return proveedorService.actualizar(id, req, usuario);
    }

    /** DELETE /api/proveedores/{id} */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        proveedorService.eliminar(id, usuario);
    }
}
