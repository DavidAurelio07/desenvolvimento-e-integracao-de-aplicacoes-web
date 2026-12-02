import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import Logo from "./Logo";
import { ROTULO_PAPEL } from "../config/app";

// Cabecalho comum com a marca, identificacao do usuario e botao de sair.
export default function Layout({ titulo, descricao, children }) {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();

  function sair() {
    logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app">
      <header className="topbar">
        <div className="topbar-interno">
          <Logo />
          {usuario && (
            <div className="usuario-box">
              <span className="usuario-nome">{usuario.nome}</span>
              <span className="papel">
                {ROTULO_PAPEL[usuario.papel] || usuario.papel}
              </span>
              <button className="btn-sair" onClick={sair}>
                Sair
              </button>
            </div>
          )}
        </div>
      </header>
      <main className="conteudo">
        {titulo && (
          <div className="cabecalho-pagina">
            <h1>{titulo}</h1>
            {descricao && <p>{descricao}</p>}
          </div>
        )}
        {children}
      </main>
    </div>
  );
}
