import { Routes, Route } from "react-router-dom";
import Login from "./pages/Login";
import Home from "./pages/Home";
import Aluno from "./pages/Aluno";
import Professor from "./pages/Professor";
import Secretaria from "./pages/Secretaria";
import RotaProtegida from "./components/RotaProtegida";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/"
        element={
          <RotaProtegida>
            <Home />
          </RotaProtegida>
        }
      />
      <Route
        path="/aluno"
        element={
          <RotaProtegida papel="ALUNO">
            <Aluno />
          </RotaProtegida>
        }
      />
      <Route
        path="/professor"
        element={
          <RotaProtegida papel="PROFESSOR">
            <Professor />
          </RotaProtegida>
        }
      />
      <Route
        path="/secretaria"
        element={
          <RotaProtegida papel="SECRETARIA">
            <Secretaria />
          </RotaProtegida>
        }
      />
    </Routes>
  );
}
