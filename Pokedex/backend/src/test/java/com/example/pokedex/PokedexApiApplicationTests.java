package com.example.pokedex;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.example.pokedex.seed.SqlScriptParser;

/**
 * Teste leve que nao sobe o contexto Spring (nao exige MongoDB).
 * Valida o parser do Script_Pokedex.sql.
 */
class PokedexApiApplicationTests {

    @Test
    void parserCarrega151Pokemons() {
        SqlScriptParser parser = new SqlScriptParser();
        SqlScriptParser.ParsedData data = parser.parseFromClasspath("data/Script_Pokedex.sql");
        assertNotNull(data);
        assert data.pokemons().size() == 151 : "esperado 151 pokemons, veio " + data.pokemons().size();
        assert data.types().size() == 18 : "esperado 18 tipos, veio " + data.types().size();
        assert data.trainers().size() == 12 : "esperado 12 treinadores, veio " + data.trainers().size();
    }
}
