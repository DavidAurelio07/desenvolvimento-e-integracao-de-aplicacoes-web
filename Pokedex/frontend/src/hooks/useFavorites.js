import { useCallback, useEffect, useState } from "react";
import { favoritesService } from "../services/favorites";

// Expõe a lista de IDs favoritos e a função para alternar um favorito.
// Usa favoritesService (hoje localStorage; no futuro, Supabase).
export default function useFavorites() {
  const [favorites, setFavorites] = useState([]);

  useEffect(() => {
    let active = true;
    favoritesService.list().then((ids) => {
      if (active) setFavorites(ids);
    });
    return () => {
      active = false;
    };
  }, []);

  const toggleFavorite = useCallback(async (id) => {
    const next = await favoritesService.toggle(id);
    setFavorites(next);
  }, []);

  return { favorites, toggleFavorite };
}
