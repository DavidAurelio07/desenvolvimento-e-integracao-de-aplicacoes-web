// Camada de acesso à API REST do backend (Spring Boot).
// A URL base vem de VITE_API_URL (.env). Padrão: http://localhost:8080/api

const BASE_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api";

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  if (!response.ok) {
    let message = `Erro ${response.status}`;
    try {
      const body = await response.json();
      if (body?.message) message = body.message;
    } catch {
      // resposta sem corpo JSON
    }
    throw new Error(message);
  }

  // 204 No Content (ex.: DELETE) não tem corpo
  if (response.status === 204) return null;
  return response.json();
}

// ---- Pokémons ----
export const pokemonApi = {
  list: () => request("/pokemons"),
  getById: (id) => request(`/pokemons/${id}`),
  searchByName: (name) => request(`/pokemons?name=${encodeURIComponent(name)}`),
  findByType: (type) => request(`/pokemons?type=${encodeURIComponent(type)}`),
  create: (pokemon) =>
    request("/pokemons", { method: "POST", body: JSON.stringify(pokemon) }),
  update: (id, pokemon) =>
    request(`/pokemons/${id}`, { method: "PUT", body: JSON.stringify(pokemon) }),
  remove: (id) => request(`/pokemons/${id}`, { method: "DELETE" }),
};

// ---- Tipos ----
export const typeApi = {
  list: () => request("/types"),
};

// ---- Treinadores ----
export const trainerApi = {
  list: () => request("/trainers"),
  getById: (id) => request(`/trainers/${id}`),
  create: (trainer) =>
    request("/trainers", { method: "POST", body: JSON.stringify(trainer) }),
  update: (id, trainer) =>
    request(`/trainers/${id}`, { method: "PUT", body: JSON.stringify(trainer) }),
  remove: (id) => request(`/trainers/${id}`, { method: "DELETE" }),
};
