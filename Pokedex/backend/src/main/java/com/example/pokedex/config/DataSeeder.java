package com.example.pokedex.config;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.TrainerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Popula o MongoDB com os dados do Script_Pokedex.sql (convertidos para JSON)
 * na primeira execucao, quando as colecoes ainda estao vazias.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final PokemonRepository pokemonRepository;
    private final TrainerRepository trainerRepository;
    private final ObjectMapper objectMapper;

    public DataSeeder(PokemonRepository pokemonRepository,
                      TrainerRepository trainerRepository,
                      ObjectMapper objectMapper) {
        this.pokemonRepository = pokemonRepository;
        this.trainerRepository = trainerRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        seedPokemons();
        seedTrainers();
    }

    private void seedPokemons() throws Exception {
        if (pokemonRepository.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("pokemons-seed.json").getInputStream()) {
            Pokemon[] pokemons = objectMapper.readValue(in, Pokemon[].class);
            List<Pokemon> list = Arrays.asList(pokemons);
            pokemonRepository.saveAll(list);
            System.out.println("[DataSeeder] " + list.size() + " pokemons inseridos no MongoDB.");
        }
    }

    private void seedTrainers() throws Exception {
        if (trainerRepository.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("trainers-seed.json").getInputStream()) {
            Trainer[] trainers = objectMapper.readValue(in, Trainer[].class);
            List<Trainer> list = Arrays.asList(trainers);
            trainerRepository.saveAll(list);
            System.out.println("[DataSeeder] " + list.size() + " trainers inseridos no MongoDB.");
        }
    }
}
