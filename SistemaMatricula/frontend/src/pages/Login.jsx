import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import Logo from "../components/Logo";
import { APP_SLOGAN } from "../config/app";

// Decoracao: uma "grade" de horarios, com alguns blocos marcados.
const BLOCOS = [
  [1, 0, 0, 2, 0],
  [0, 2, 1, 0, 0],
  [0, 0, 0, 1, 2],
  [2, 0, 1, 0, 0],
];

export default function Login() {
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [aviso, setAviso] = useState(() => {
    const msg = localStorage.getItem("sm_aviso");
    if (msg) localStorage.removeItem("sm_aviso");
    return msg || "";
  });
  const [carregando, setCarregando] = useState(false);
  const { login: autenticar } = useAuth();
  const navigate = useNavigate();

  async function enviar(e) {
    e.preventDefault();
    setErro("");
    setAviso("");
    setCarregando(true);
    try {
      await autenticar(login, senha);
      navigate("/", { replace: true });
    } catch (err) {
      setErro(err.message || "Não foi possível entrar. Tente novamente.");
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className="login-pagina">
      <aside className="login-marca">
        <Logo grande />
        <p className="login-slogan">{APP_SLOGAN}</p>
        <div className="grade-deco" aria-hidden="true">
          {BLOCOS.flat().map((tipo, i) => (
            <span
              key={i}
              className={
                tipo === 1 ? "bloco azul" : tipo === 2 ? "bloco marca" : "bloco"
              }
            />
          ))}
        </div>
      </aside>

      <main className="login-form-area">
        <form className="login-form" onSubmit={enviar}>
          <h1>Entrar</h1>
          <p className="login-sub">Use o login e a senha da sua universidade.</p>

          {aviso && (
            <p className="aviso-ok" role="status">
              {aviso}
            </p>
          )}

          <label>
            Login
            <input
              type="text"
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              autoComplete="username"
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
              autoComplete="current-password"
              required
            />
          </label>

          {erro && (
            <p className="erro" role="alert">
              {erro}
            </p>
          )}

          <button type="submit" disabled={carregando}>
            {carregando ? "Entrando…" : "Entrar"}
          </button>

          <p className="dica">
            Contas de teste: <code>secretaria</code>, <code>professor</code> e{" "}
            <code>aluno1</code>, todas com a senha <code>123456</code>.
          </p>
        </form>
      </main>
    </div>
  );
}
