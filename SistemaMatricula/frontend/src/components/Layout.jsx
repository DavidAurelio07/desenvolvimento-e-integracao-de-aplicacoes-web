import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

// Cabecalho comum com identificacao do usuario e botao de sair.
export default function Layout({ titulo, children }) {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();

  function sair() {
    logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app">
      <header className="topbar">
        <div>
          <h1>Sistema de Matriculas</h1>
          {titulo && <span className="subtitulo">{titulo}</span>}
        </div>
        {usuario && (
          <div className="usuario-box">
            <span>
              {usuario.nome} <small>({usuario.papel})</small>
            </span>
            <button className="btn-sair" onClick={sair}>
              Sair
            </button>
          </div>
        )}
      </header>
      <main className="conteudo">{children}</main>
    </div>
  );
}
