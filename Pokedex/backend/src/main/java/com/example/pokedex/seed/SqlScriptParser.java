package com.example.pokedex.seed;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.io.ClassPathResource;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Stats;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.TypeRef;

/**
 * Le o Script_Pokedex.sql e converte os INSERTs em objetos de dominio
 * (Pokemon com Stats + tipos embutidos, PokemonType e Trainer).
 */
public class SqlScriptParser {

    /** Resultado do parse das 5 tabelas do script. */
    public record ParsedData(List<Pokemon> pokemons, List<PokemonType> types, List<Trainer> trainers) {
    }

    public ParsedData parseFromClasspath(String classpathLocation) {
        String sql = readResource(classpathLocation);
        return parse(sql);
    }

    public ParsedData parse(String sql) {
        Map<Integer, String> typeNames = parseTypes(sql);
        Map<Integer, List<Integer>> pokemonTypeIds = parseRelPokemonType(sql);
        Map<Integer, List<Integer>> trainerPokemons = parseRelTrainerPokemon(sql);

        List<Pokemon> pokemons = parsePokemons(sql, typeNames, pokemonTypeIds);

        List<PokemonType> types = new ArrayList<>();
        typeNames.forEach((id, name) -> types.add(new PokemonType(id, name)));

        List<Trainer> trainers = parseTrainers(sql, trainerPokemons);

        return new ParsedData(pokemons, types, trainers);
    }

    // ---- Types ----
    private Map<Integer, String> parseTypes(String sql) {
        Map<Integer, String> map = new LinkedHashMap<>();
        String block = sectionValues(sql, "INSERT INTO Types");
        Matcher m = Pattern.compile("\\((\\d+),\\s*'([^']+)'\\)").matcher(block);
        while (m.find()) {
            map.put(Integer.parseInt(m.group(1)), m.group(2));
        }
        return map;
    }

    // ---- Rel_Pokemon_Type ----
    private Map<Integer, List<Integer>> parseRelPokemonType(String sql) {
        Map<Integer, List<Integer>> map = new LinkedHashMap<>();
        String block = sectionValues(sql, "INSERT INTO Rel_Pokemon_Type");
        Matcher m = Pattern.compile("\\((\\d+),\\s*(\\d+)\\)").matcher(block);
        while (m.find()) {
            int pokemonId = Integer.parseInt(m.group(1));
            int typeId = Integer.parseInt(m.group(2));
            map.computeIfAbsent(pokemonId, k -> new ArrayList<>()).add(typeId);
        }
        return map;
    }

    // ---- Rel_Trainer_Pokemon (remove duplicatas preservando a ordem) ----
    private Map<Integer, List<Integer>> parseRelTrainerPokemon(String sql) {
        Map<Integer, List<Integer>> map = new LinkedHashMap<>();
        String block = sectionValues(sql, "INSERT INTO Rel_Trainer_Pokemon");
        Matcher m = Pattern.compile("\\((\\d+),\\s*(\\d+)\\)").matcher(block);
        while (m.find()) {
            int trainerId = Integer.parseInt(m.group(1));
            int pokemonId = Integer.parseInt(m.group(2));
            List<Integer> list = map.computeIfAbsent(trainerId, k -> new ArrayList<>());
            if (!list.contains(pokemonId)) {
                list.add(pokemonId);
            }
        }
        return map;
    }

    // ---- Pokemon ----
    private List<Pokemon> parsePokemons(String sql, Map<Integer, String> typeNames,
                                        Map<Integer, List<Integer>> pokemonTypeIds) {
        List<Pokemon> pokemons = new ArrayList<>();
        String block = sectionValues(sql, "INSERT INTO Pokemon");
        // nome pode conter aspas escapadas ('') como em Farfetch''d
        Matcher m = Pattern.compile(
                "\\((\\d+),\\s*'((?:[^']|'')*)',\\s*(\\d+),\\s*(\\d+),\\s*(\\d+),\\s*(\\d+),\\s*(\\d+),\\s*(\\d+)\\)")
                .matcher(block);
        while (m.find()) {
            int id = Integer.parseInt(m.group(1));
            String name = m.group(2).replace("''", "'");
            Stats stats = new Stats(
                    Integer.parseInt(m.group(3)),
                    Integer.parseInt(m.group(4)),
                    Integer.parseInt(m.group(5)),
                    Integer.parseInt(m.group(6)),
                    Integer.parseInt(m.group(7)),
                    Integer.parseInt(m.group(8)));
            List<TypeRef> types = new ArrayList<>();
            for (Integer typeId : pokemonTypeIds.getOrDefault(id, List.of())) {
                types.add(new TypeRef(typeId, typeNames.get(typeId)));
            }
            pokemons.add(new Pokemon(id, name, stats, types));
        }
        return pokemons;
    }

    // ---- Trainers ----
    private List<Trainer> parseTrainers(String sql, Map<Integer, List<Integer>> trainerPokemons) {
        List<Trainer> trainers = new ArrayList<>();
        String block = sectionValues(sql, "INSERT INTO Trainers");
        Matcher m = Pattern.compile("\\((\\d+),\\s*'((?:[^']|'')*)',\\s*(\\d+)\\)").matcher(block);
        while (m.find()) {
            int id = Integer.parseInt(m.group(1));
            String name = m.group(2).replace("''", "'");
            int badges = Integer.parseInt(m.group(3));
            List<Integer> pokemonIds = new ArrayList<>(trainerPokemons.getOrDefault(id, List.of()));
            trainers.add(new Trainer(id, name, badges, pokemonIds));
        }
        return trainers;
    }

    /** Extrai o trecho entre "VALUES" e o ";" que fecha o INSERT indicado. */
    private String sectionValues(String sql, String insertMarker) {
        int start = sql.indexOf(insertMarker);
        if (start < 0) {
            throw new IllegalStateException("Marcador nao encontrado no SQL: " + insertMarker);
        }
        int valuesIdx = sql.indexOf("VALUES", start);
        int end = sql.indexOf(';', valuesIdx);
        return sql.substring(valuesIdx + "VALUES".length(), end);
    }

    private String readResource(String location) {
        try (InputStream in = new ClassPathResource(location).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o script SQL: " + location, e);
        }
    }
}
