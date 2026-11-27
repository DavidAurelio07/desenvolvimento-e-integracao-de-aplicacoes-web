package com.example.pokedex.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.pokedex.model.PokemonType;
import com.example.pokedex.repository.TypeRepository;

@Service
public class TypeService {

    private final TypeRepository repository;

    public TypeService(TypeRepository repository) {
        this.repository = repository;
    }

    public List<PokemonType> findAll() {
        return repository.findAll();
    }
}
