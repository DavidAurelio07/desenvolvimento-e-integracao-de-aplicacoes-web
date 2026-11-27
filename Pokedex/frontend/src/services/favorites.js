// Persistência dos favoritos.
// Hoje usa localStorage. A assinatura (async) já está pronta para,
// no futuro, trocar por Supabase sem alterar os componentes/hooks.

const STORAGE_KEY = "pokedex-favorites";

function read() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved !== null ? JSON.parse(saved) : [];
  } catch {
    return [];
  }
}

function write(ids) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(ids));
  } catch {
    // sem persistência (aba anônima), mas o app continua funcionando
  }
}

export const favoritesService = {
  // Retorna a lista de IDs favoritados
  async list() {
    return read();
  },

  // Adiciona/remove um favorito e retorna a lista atualizada
  async toggle(id) {
    const current = read();
    const next = current.includes(id)
      ? current.filter((favoriteId) => favoriteId !== id)
      : [...current, id];
    write(next);
    return next;
  },
};
