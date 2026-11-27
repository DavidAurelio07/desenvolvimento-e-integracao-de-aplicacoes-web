package com.example.pokedex.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.service.PokemonService;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    // GET /api/pokemons           -> lista todos
    // GET /api/pokemons?name=pika -> busca por nome (desafio opcional)
    // GET /api/pokemons?type=Fire -> busca por tipo (desafio opcional)
    @GetMapping
    public List<Pokemon> list(@RequestParam(required = false) String name,
                              @RequestParam(required = false) String type) {
        if (name != null && !name.isBlank()) {
            return service.searchByName(name);
        }
        if (type != null && !type.isBlank()) {
            return service.findByType(type);
        }
        return service.findAll();
    }

    // GET /api/pokemons/{id} -> busca por id
    @GetMapping("/{id}")
    public ResponseEntity<Pokemon> getById(@PathVariable Integer id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/pokemons -> cadastra
    @PostMapping
    public ResponseEntity<Pokemon> create(@RequestBody Pokemon pokemon) {
        Pokemon created = service.create(pokemon);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/pokemons/{id} -> atualiza
    @PutMapping("/{id}")
    public ResponseEntity<Pokemon> update(@PathVariable Integer id, @RequestBody Pokemon pokemon) {
        return service.update(id, pokemon)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/pokemons/{id} -> remove
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
