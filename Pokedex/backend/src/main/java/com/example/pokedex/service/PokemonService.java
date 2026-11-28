package com.example.pokedex.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.TypeRef;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.TypeRepository;

@Service
public class PokemonService {

    private final PokemonRepository repository;
    private final TypeRepository typeRepository;

    public PokemonService(PokemonRepository repository, TypeRepository typeRepository) {
        this.repository = repository;
        this.typeRepository = typeRepository;
    }

    public List<Pokemon> findAll() {
        return resolveTypes(repository.findAll());
    }

    public Pokemon findById(Integer id) {
        return resolveTypes(List.of(findDocument(id))).getFirst();
    }

    public List<Pokemon> searchByName(String name) {
        return resolveTypes(repository.findByNameContainingIgnoreCase(name));
    }

    public List<Pokemon> findByType(String typeName) {
        List<Integer> typeIds = typeRepository.findByNameIgnoreCase(typeName).stream()
                .map(PokemonType::getId)
                .toList();
        return resolveTypes(repository.findByTypeIdsInOrTypes_NameIgnoreCase(typeIds, typeName));
    }

    public Pokemon create(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(nextId());
        }
        return repository.save(pokemon);
    }

    public Pokemon update(Integer id, Pokemon data) {
        Pokemon existing = findDocument(id);
        existing.setName(data.getName());
        existing.setStats(data.getStats());
        existing.setTypes(data.getTypes());
        existing.setTypeIds(List.of());
        return repository.save(existing);
    }

    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pokemon nao encontrado: id " + id);
        }
        repository.deleteById(id);
    }

    private Pokemon findDocument(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokemon nao encontrado: id " + id));
    }

    private List<Pokemon> resolveTypes(List<Pokemon> pokemons) {
        List<Integer> typeIds = pokemons.stream()
                .flatMap(pokemon -> pokemon.getTypeIds().stream())
                .distinct()
                .toList();
        if (typeIds.isEmpty()) {
            return pokemons;
        }

        Map<Integer, TypeRef> types = typeRepository.findAllById(typeIds).stream()
                .collect(Collectors.toMap(PokemonType::getId, type -> new TypeRef(type.getId(), type.getName())));
        for (Pokemon pokemon : pokemons) {
            if (!pokemon.getTypeIds().isEmpty()) {
                pokemon.setTypes(pokemon.getTypeIds().stream()
                        .map(types::get)
                        .filter(Objects::nonNull)
                        .toList());
            }
        }
        return pokemons;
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
