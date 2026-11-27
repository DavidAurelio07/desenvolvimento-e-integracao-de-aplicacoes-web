package com.example.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.pokedex.model.PokemonType;

public interface TypeRepository extends MongoRepository<PokemonType, Integer> {
}
