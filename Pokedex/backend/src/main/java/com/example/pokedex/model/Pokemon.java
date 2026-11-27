package com.example.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da colecao "pokemons".
 * Atributos ficam embutidos em {@link Stats} e os tipos em uma lista de {@link TypeRef}.
 */
@Document(collection = "pokemons")
public class Pokemon {

    @Id
    private Integer id;

    private String name;
    private Stats stats = new Stats();
    private List<TypeRef> types = new ArrayList<>();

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
}
