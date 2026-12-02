import { Navigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

// Redireciona cada perfil para a sua area principal.
export default function Home() {
  const { usuario } = useAuth();

  switch (usuario.papel) {
    case "ALUNO":
      return <Navigate to="/aluno" replace />;
    case "PROFESSOR":
      return <Navigate to="/professor" replace />;
    case "SECRETARIA":
      return <Navigate to="/secretaria" replace />;
    default:
      return <Navigate to="/login" replace />;
  }
}
