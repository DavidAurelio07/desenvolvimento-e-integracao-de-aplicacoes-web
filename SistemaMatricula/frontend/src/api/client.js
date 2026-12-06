// Cliente HTTP central: injeta o token JWT e trata erros da API.
const BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

const TOKEN_KEY = "sm_token";

export function salvarToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function lerToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function removerToken() {
  localStorage.removeItem(TOKEN_KEY);
}

async function request(metodo, caminho, corpo) {
  const headers = { "Content-Type": "application/json" };
  const token = lerToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const resposta = await fetch(`${BASE_URL}${caminho}`, {
    method: metodo,
    headers,
    body: corpo !== undefined ? JSON.stringify(corpo) : undefined,
  });

  // Sessao expirada/invalida: token ausente ou nao aceito pelo servidor.
  // Em rotas que nao sejam o login, limpa a sessao e avisa a aplicacao.
  if (resposta.status === 401 && !caminho.startsWith("/api/auth/")) {
    removerToken();
    window.dispatchEvent(new Event("sessao-expirada"));
    throw new Error("Sessão expirada. Entre novamente.");
  }

  if (resposta.status === 204) {
    return null;
  }

  let dados = null;
  const texto = await resposta.text();
  if (texto) {
    try {
      dados = JSON.parse(texto);
    } catch {
      dados = texto;
    }
  }

  if (!resposta.ok) {
    const mensagem =
      (dados && (dados.erro || Object.values(dados)[0])) ||
      `Erro ${resposta.status}`;
    throw new Error(mensagem);
  }

  return dados;
}

export const api = {
  get: (caminho) => request("GET", caminho),
  post: (caminho, corpo) => request("POST", caminho, corpo),
  put: (caminho, corpo) => request("PUT", caminho, corpo),
  del: (caminho) => request("DELETE", caminho),
};
