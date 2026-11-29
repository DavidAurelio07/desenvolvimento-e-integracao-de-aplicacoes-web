package com.example.pokedex.seed;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.TypeRepository;
import com.example.pokedex.repository.TrainerRepository;
import com.example.pokedex.seed.SqlScriptParser.ParsedData;

/**
 * Popula coleções vazias a partir do Script_Pokedex.sql quando habilitado.
 */
@Component
@ConditionalOnProperty(name = "pokedex.seed.enabled", havingValue = "true")
public class DatabaseSeeder implements CommandLineRunner {

    private static final String SQL_LOCATION = "data/Script_Pokedex.sql";

    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final SqlScriptParser parser = new SqlScriptParser();

    public DatabaseSeeder(PokemonRepository pokemonRepository,
                          TypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    @Override
    public void run(String... args) {
        boolean needPokemons = pokemonRepository.count() == 0;
        boolean needTypes = typeRepository.count() == 0;
        boolean needTrainers = trainerRepository.count() == 0;

        if (!needPokemons && !needTypes && !needTrainers) {
            return;
        }

        ParsedData data = parser.parseFromClasspath(SQL_LOCATION);

        if (needTypes) {
            typeRepository.saveAll(data.types());
            System.out.println("[DatabaseSeeder] " + data.types().size() + " tipos inseridos.");
        }
        if (needPokemons) {
            pokemonRepository.saveAll(data.pokemons());
            System.out.println("[DatabaseSeeder] " + data.pokemons().size() + " pokemons inseridos.");
        }
        if (needTrainers) {
            trainerRepository.saveAll(data.trainers());
            System.out.println("[DatabaseSeeder] " + data.trainers().size() + " treinadores inseridos.");
        }
    }
}
