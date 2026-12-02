import { useEffect, useState } from "react";
import { api } from "../api/client";
import Layout from "../components/Layout";

export default function Professor() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [erro, setErro] = useState(null);

  useEffect(() => {
    api
      .get("/api/professor/disciplinas")
      .then(setDisciplinas)
      .catch((err) => setErro(err.message));
  }, []);

  async function verAlunos(disciplina) {
    setErro(null);
    setSelecionada(disciplina);
    try {
      const lista = await api.get(
        `/api/professor/disciplinas/${disciplina.id}/alunos`,
      );
      setAlunos(lista);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <Layout
      titulo="Minhas turmas"
      descricao="Veja quem está matriculado em cada uma das suas disciplinas."
    >
      {erro && <p className="erro">{erro}</p>}

      <div className="colunas">
        <section className="painel">
          <h2>Disciplinas</h2>
          <ul className="lista-selecao">
            {disciplinas.map((d) => (
              <li key={d.id}>
                <button
                  className={selecionada?.id === d.id ? "selecionado" : ""}
                  onClick={() => verAlunos(d)}
                >
                  {d.nome} <small>({d.inscritos} {d.inscritos === 1 ? "aluno" : "alunos"})</small>
                </button>
              </li>
            ))}
          </ul>
        </section>

        <section className="painel">
          <h2>
            {selecionada
              ? `Alunos em ${selecionada.nome}`
              : "Escolha uma disciplina"}
          </h2>
          {selecionada && alunos.length === 0 && (
            <p className="vazio">Nenhum aluno matriculado nesta disciplina.</p>
          )}
          {alunos.length > 0 && (
            <table className="tabela">
              <thead>
                <tr>
                  <th>Matrícula</th>
                  <th>Nome</th>
                </tr>
              </thead>
              <tbody>
                {alunos.map((a) => (
                  <tr key={a.id}>
                    <td>{a.numeroMatricula}</td>
                    <td>{a.nome}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      </div>
    </Layout>
  );
}
