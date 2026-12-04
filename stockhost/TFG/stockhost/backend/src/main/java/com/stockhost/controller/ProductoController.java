package com.stockhost.controller;

import com.stockhost.dto.ProductoRequest;
import com.stockhost.dto.ProductoResponse;
import com.stockhost.model.Usuario;
import com.stockhost.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /** GET /api/productos?q=texto  (q es opcional) */
    @GetMapping
    public List<ProductoResponse> listar(@AuthenticationPrincipal Usuario usuario,
                                         @RequestParam(name = "q", required = false) String q) {
        return productoService.listar(usuario, q);
    }

    /** GET /api/productos/{id} */
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return productoService.obtener(id, usuario);
    }

    /** POST /api/productos */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req, @AuthenticationPrincipal Usuario usuario) {
        return productoService.crear(req, usuario);
    }

    /** PUT /api/productos/{id} */
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req,
                                       @AuthenticationPrincipal Usuario usuario) {
        return productoService.actualizar(id, req, usuario);
    }

    /** DELETE /api/productos/{id} */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        productoService.eliminar(id, usuario);
    }
}
