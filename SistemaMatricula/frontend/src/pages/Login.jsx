import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

export default function Login() {
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);
  const { login: autenticar } = useAuth();
  const navigate = useNavigate();

  async function enviar(e) {
    e.preventDefault();
    setErro("");
    setCarregando(true);
    try {
      await autenticar(login, senha);
      navigate("/", { replace: true });
    } catch (err) {
      setErro(err.message || "Falha ao autenticar.");
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className="login-container">
      <form className="login-card" onSubmit={enviar}>
        <h1>Sistema de Matriculas</h1>
        <p className="login-sub">Acesse com seu login e senha</p>

        <label>
          Login
          <input
            type="text"
            value={login}
            onChange={(e) => setLogin(e.target.value)}
            autoFocus
            required
          />
        </label>

        <label>
          Senha
          <input
            type="password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            required
          />
        </label>

        {erro && <p className="erro">{erro}</p>}

        <button type="submit" disabled={carregando}>
          {carregando ? "Entrando..." : "Entrar"}
        </button>

        <p className="dica">
          Testes: <code>secretaria</code> / <code>professor</code> /{" "}
          <code>aluno1</code> &mdash; senha <code>123456</code>
        </p>
      </form>
    </div>
  );
}
