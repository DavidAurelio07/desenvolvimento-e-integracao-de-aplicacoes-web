package com.example.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.model.PokemonType;
import com.example.pokedex.service.TypeService;

/**
 * Endpoints de tipos (usado pelo filtro por tipo no frontend).
 */
@RestController
@RequestMapping("/api/types")
public class TypeController {

    private final TypeService service;

    public TypeController(TypeService service) {
        this.service = service;
    }

    // GET /api/types -> lista todos os tipos
    @GetMapping
    public List<PokemonType> list() {
        return service.findAll();
    }
}
