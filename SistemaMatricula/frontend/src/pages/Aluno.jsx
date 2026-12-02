import { useEffect, useState } from "react";
import { api } from "../api/client";
import Layout from "../components/Layout";

export default function Aluno() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [semestre, setSemestre] = useState(null);
  const [mensagem, setMensagem] = useState(null);
  const [erro, setErro] = useState(null);
  const [carregando, setCarregando] = useState(true);

  async function carregar() {
    setCarregando(true);
    setErro(null);
    try {
      const [disc, minhas, sem] = await Promise.all([
        api.get("/api/matriculas/disciplinas"),
        api.get("/api/matriculas/minhas"),
        api.get("/api/matriculas/semestre-atual"),
      ]);
      setDisciplinas(disc);
      setMatriculas(minhas);
      setSemestre(sem);
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function limparAvisos() {
    setMensagem(null);
    setErro(null);
  }

  async function matricular(disciplinaId) {
    limparAvisos();
    if (!semestre) {
      setErro("Nao ha periodo de matriculas aberto.");
      return;
    }
    try {
      await api.post("/api/matriculas", {
        disciplinaId,
        semestreId: semestre.id,
      });
      setMensagem("Matricula realizada com sucesso.");
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function cancelar(matriculaId) {
    limparAvisos();
    try {
      await api.post(`/api/matriculas/${matriculaId}/cancelar`);
      setMensagem("Matricula cancelada.");
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  const ativas = matriculas.filter((m) => m.status === "ATIVA");
  const idsAtivos = new Set(ativas.map((m) => m.disciplinaId));
  const obrigatorias = ativas.filter((m) => m.tipo === "OBRIGATORIA").length;
  const optativas = ativas.filter((m) => m.tipo === "OPTATIVA").length;

  return (
    <Layout titulo="Area do Aluno">
      {carregando ? (
        <p>Carregando...</p>
      ) : (
        <>
          <section className="painel">
            <h2>Resumo do semestre</h2>
            {semestre ? (
              <p>
                Semestre {semestre.ano}/{semestre.periodo} &mdash; obrigatorias:{" "}
                <strong>{obrigatorias}/4</strong>, optativas:{" "}
                <strong>{optativas}/2</strong>
              </p>
            ) : (
              <p className="erro">Nenhum periodo de matriculas aberto.</p>
            )}
          </section>

          {mensagem && <p className="aviso-ok">{mensagem}</p>}
          {erro && <p className="erro">{erro}</p>}

          <section className="painel">
            <h2>Disciplinas disponiveis</h2>
            <table className="tabela">
              <thead>
                <tr>
                  <th>Disciplina</th>
                  <th>Tipo</th>
                  <th>Creditos</th>
                  <th>Vagas</th>
                  <th>Acao</th>
                </tr>
              </thead>
              <tbody>
                {disciplinas.map((d) => {
                  const matriculado = idsAtivos.has(d.id);
                  const lotada = d.inscritos >= d.vagasMaximas;
                  return (
                    <tr key={d.id}>
                      <td>{d.nome}</td>
                      <td>{d.tipo}</td>
                      <td>{d.creditos}</td>
                      <td>
                        {d.inscritos}/{d.vagasMaximas}
                      </td>
                      <td>
                        {matriculado ? (
                          <span className="tag ativa">Matriculado</span>
                        ) : (
                          <button
                            onClick={() => matricular(d.id)}
                            disabled={lotada || !semestre}
                          >
                            {lotada ? "Lotada" : "Matricular"}
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </section>

          <section className="painel">
            <h2>Minhas matriculas</h2>
            {matriculas.length === 0 ? (
              <p>Voce ainda nao possui matriculas.</p>
            ) : (
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Disciplina</th>
                    <th>Tipo</th>
                    <th>Status</th>
                    <th>Acao</th>
                  </tr>
                </thead>
                <tbody>
                  {matriculas.map((m) => (
                    <tr key={m.id}>
                      <td>{m.disciplinaNome}</td>
                      <td>{m.tipo}</td>
                      <td>
                        <span
                          className={`tag ${m.status === "ATIVA" ? "ativa" : "cancelada"}`}
                        >
                          {m.status}
                        </span>
                      </td>
                      <td>
                        {m.status === "ATIVA" && (
                          <button
                            className="btn-perigo"
                            onClick={() => cancelar(m.id)}
                          >
                            Cancelar
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </section>
        </>
      )}
    </Layout>
  );
}
