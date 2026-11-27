import { useCallback, useEffect, useState } from "react";
import { pokemonApi, typeApi } from "../services/api";

// Carrega os Pokémon e os tipos da API e expõe as operações de CRUD.
// Após criar/editar/excluir, recarrega a lista para refletir o MongoDB.
export default function usePokedex() {
  const [pokemon, setPokemon] = useState([]);
  const [types, setTypes] = useState([]);
  const [status, setStatus] = useState("loading"); // loading | ok | error
  const [error, setError] = useState(null);

  const load = useCallback(async () => {
    setStatus("loading");
    setError(null);
    try {
      const [pokemonData, typeData] = await Promise.all([
        pokemonApi.list(),
        typeApi.list(),
      ]);
      setPokemon(pokemonData);
      setTypes(typeData);
      setStatus("ok");
    } catch (err) {
      setError(err.message);
      setStatus("error");
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const createPokemon = useCallback(
    async (data) => {
      const created = await pokemonApi.create(data);
      await load();
      return created;
    },
    [load],
  );

  const updatePokemon = useCallback(
    async (id, data) => {
      const updated = await pokemonApi.update(id, data);
      await load();
      return updated;
    },
    [load],
  );

  const deletePokemon = useCallback(
    async (id) => {
      await pokemonApi.remove(id);
      await load();
    },
    [load],
  );

  return {
    pokemon,
    types,
    status,
    error,
    reload: load,
    createPokemon,
    updatePokemon,
    deletePokemon,
  };
}
