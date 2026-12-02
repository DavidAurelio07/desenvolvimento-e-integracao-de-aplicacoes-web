import { Navigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

// Protege rotas: exige login e, opcionalmente, um papel especifico.
export default function RotaProtegida({ children, papel }) {
  const { usuario, autenticado } = useAuth();

  if (!autenticado) {
    return <Navigate to="/login" replace />;
  }

  if (papel && usuario.papel !== papel) {
    return <Navigate to="/" replace />;
  }

  return children;
}
