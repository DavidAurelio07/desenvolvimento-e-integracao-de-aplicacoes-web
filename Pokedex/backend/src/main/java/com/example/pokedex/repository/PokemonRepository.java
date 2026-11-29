package com.example.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.pokedex.model.Pokemon;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    // Busca por nome (ignora maiusculas/minusculas) - desafio opcional
    List<Pokemon> findByNameContainingIgnoreCase(String name);

    List<Pokemon> findByTypeIdsInOrTypes_NameIgnoreCase(List<Integer> typeIds, String typeName);
}
