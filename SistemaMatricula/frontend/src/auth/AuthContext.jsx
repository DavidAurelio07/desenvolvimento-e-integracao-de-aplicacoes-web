import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { api, salvarToken, removerToken, lerToken } from "../api/client";

const AuthContext = createContext(null);

const USUARIO_KEY = "sm_usuario";
const AVISO_KEY = "sm_aviso";

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    // So considera logado se ha token e usuario salvos.
    const salvo = localStorage.getItem(USUARIO_KEY);
    if (!lerToken() || !salvo) {
      return null;
    }
    return JSON.parse(salvo);
  });

  async function login(loginUsuario, senha) {
    const dados = await api.post("/api/auth/login", {
      login: loginUsuario,
      senha,
    });
    salvarToken(dados.token);
    const perfil = {
      nome: dados.nome,
      login: dados.login,
      papel: dados.papel,
    };
    localStorage.setItem(USUARIO_KEY, JSON.stringify(perfil));
    setUsuario(perfil);
    return perfil;
  }

  function logout() {
    removerToken();
    localStorage.removeItem(USUARIO_KEY);
    setUsuario(null);
  }

  // Quando o cliente HTTP detecta 401, encerra a sessao e guarda o aviso
  // para a tela de login exibir.
  useEffect(() => {
    function aoExpirar() {
      localStorage.setItem(AVISO_KEY, "Sessão expirada. Entre novamente.");
      logout();
    }
    window.addEventListener("sessao-expirada", aoExpirar);
    return () => window.removeEventListener("sessao-expirada", aoExpirar);
  }, []);

  const valor = useMemo(
    () => ({ usuario, login, logout, autenticado: !!usuario }),
    [usuario],
  );

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth deve ser usado dentro de AuthProvider");
  }
  return ctx;
}
