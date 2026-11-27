package com.example.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.pokedex.model.Pokemon;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    // Busca por nome (ignora maiúsculas/minúsculas) - desafio opcional
    List<Pokemon> findByNameContainingIgnoreCase(String name);

    // Busca por tipo - desafio opcional
    List<Pokemon> findByTypesContainingIgnoreCase(String type);
}
