package com.example.pokedex.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.repository.PokemonRepository;

@Service
public class PokemonService {

    private final PokemonRepository repository;

    public PokemonService(PokemonRepository repository) {
        this.repository = repository;
    }

    public List<Pokemon> findAll() {
        return repository.findAll();
    }

    public Optional<Pokemon> findById(Integer id) {
        return repository.findById(id);
    }

    public List<Pokemon> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    public List<Pokemon> findByType(String type) {
        return repository.findByTypesContainingIgnoreCase(type);
    }

    public Pokemon create(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(nextId());
        }
        return repository.save(pokemon);
    }

    public Optional<Pokemon> update(Integer id, Pokemon data) {
        return repository.findById(id).map(existing -> {
            existing.setName(data.getName());
            existing.setHp(data.getHp());
            existing.setAttack(data.getAttack());
            existing.setDefense(data.getDefense());
            existing.setSpecialAttack(data.getSpecialAttack());
            existing.setSpecialDefense(data.getSpecialDefense());
            existing.setSpeed(data.getSpeed());
            existing.setTypes(data.getTypes());
            return repository.save(existing);
        });
    }

    public boolean delete(Integer id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    // Gera o próximo id sequencial quando o cliente não informa um
    private Integer nextId() {
        return repository.findAll().stream()
                .map(Pokemon::getId)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }
}
