package com.example.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.pokedex.model.PokemonType;

public interface TypeRepository extends MongoRepository<PokemonType, Integer> {
    List<PokemonType> findByNameIgnoreCase(String name);
}
