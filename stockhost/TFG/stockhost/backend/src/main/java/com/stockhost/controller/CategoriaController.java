package com.stockhost.controller;

import com.stockhost.dto.CategoriaResponse;
import com.stockhost.model.Unidad;
import com.stockhost.repository.CategoriaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/** Datos auxiliares para rellenar los desplegables de la app. */
@RestController
@RequestMapping("/api")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    /** GET /api/categorias */
    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(CategoriaResponse::from)
                .toList();
    }

    /** GET /api/unidades */
    @GetMapping("/unidades")
    public List<String> unidades() {
        return Arrays.stream(Unidad.values()).map(Enum::name).toList();
    }
}
