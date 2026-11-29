package com.example.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Documento da coleção "pokemons". Os registros importados guardam os IDs dos tipos.
 * A API apresenta os tipos como objetos com ID e nome.
 */
@Document(collection = "pokemons")
public class Pokemon {

    @Id
    private Integer id;

    private String name;
    private Stats stats = new Stats();
    private List<TypeRef> types = new ArrayList<>();
    private List<Integer> typeIds = List.of();

    public Pokemon() {
    }

    public Pokemon(Integer id, String name, Stats stats, List<TypeRef> types) {
        this.id = id;
        this.name = name;
        this.stats = stats != null ? stats : new Stats();
        this.types = types != null ? types : new ArrayList<>();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats != null ? stats : new Stats();
    }

    public List<TypeRef> getTypes() {
        return types;
    }

    public void setTypes(List<TypeRef> types) {
        this.types = types != null ? types : new ArrayList<>();
    }

    @JsonIgnore
    public List<Integer> getTypeIds() {
        return typeIds;
    }

    public void setTypeIds(List<Integer> typeIds) {
        this.typeIds = typeIds != null ? typeIds : List.of();
    }
}
