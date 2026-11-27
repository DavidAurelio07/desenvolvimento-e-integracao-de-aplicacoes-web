package com.example.pokedex.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.example.pokedex.exception.ResourceNotFoundException;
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

    public Pokemon findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokemon nao encontrado: id " + id));
    }

    public List<Pokemon> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    public List<Pokemon> findByType(String typeName) {
        return repository.findByTypes_NameIgnoreCase(typeName);
    }

    public Pokemon create(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(nextId());
        }
        return repository.save(pokemon);
    }

    public Pokemon update(Integer id, Pokemon data) {
        Pokemon existing = findById(id);
        existing.setName(data.getName());
        existing.setStats(data.getStats());
        existing.setTypes(data.getTypes());
        return repository.save(existing);
    }

    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pokemon nao encontrado: id " + id);
        }
        repository.deleteById(id);
    }

    // Gera o proximo id sequencial quando o cliente nao informa um
    private Integer nextId() {
        return repository.findAll().stream()
                .map(Pokemon::getId)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }
}
