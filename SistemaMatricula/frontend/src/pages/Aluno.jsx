import { useEffect, useState } from "react";
import { api } from "../api/client";
import Layout from "../components/Layout";
import { ROTULO_TIPO, ROTULO_STATUS } from "../config/app";

// Barrinhas que mostram quantas vagas do limite o aluno ja usou.
function Quota({ rotulo, usadas, limite, classe }) {
  return (
    <div>
      <div className="quota-topo">
        <span>{rotulo}</span>
        <strong>
          {usadas}/{limite}
        </strong>
      </div>
      <div
        className={`pips ${classe}`}
        role="img"
        aria-label={`${rotulo}: ${usadas} de ${limite}`}
      >
        {Array.from({ length: limite }).map((_, i) => (
          <span key={i} className={i < usadas ? "pip cheio" : "pip"} />
        ))}
      </div>
    </div>
  );
}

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
      setErro("Não há período de matrículas aberto.");
      return;
    }
    try {
      await api.post("/api/matriculas", {
        disciplinaId,
        semestreId: semestre.id,
      });
      setMensagem("Matrícula realizada.");
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function cancelar(matriculaId) {
    limparAvisos();
    try {
      await api.post(`/api/matriculas/${matriculaId}/cancelar`);
      setMensagem("Matrícula cancelada.");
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
    <Layout
      titulo="Minha matrícula"
      descricao="Escolha suas disciplinas durante o período de matrículas."
    >
      {carregando ? (
        <p className="vazio">Carregando…</p>
      ) : (
        <>
          <section className="painel">
            {semestre ? (
              <div className="resumo">
                <div className="resumo-semestre">
                  <small>Semestre</small>
                  <strong>
                    {semestre.ano}/{semestre.periodo}
                  </strong>
                </div>
                <Quota
                  rotulo="Obrigatórias"
                  usadas={obrigatorias}
                  limite={4}
                  classe="obrigatorias"
                />
                <Quota
                  rotulo="Optativas"
                  usadas={optativas}
                  limite={2}
                  classe="optativas"
                />
              </div>
            ) : (
              <p className="erro">
                Não há período de matrículas aberto. Volte quando a secretaria
                abrir um novo período.
              </p>
            )}
          </section>

          {mensagem && <p className="aviso-ok">{mensagem}</p>}
          {erro && <p className="erro">{erro}</p>}

          <section className="painel">
            <h2>Disciplinas disponíveis</h2>
            {semestre && disciplinas.length === 0 && (
              <p className="vazio">
                Ainda não há disciplinas no currículo deste semestre. Aguarde a
                secretaria publicar o currículo.
              </p>
            )}
            {disciplinas.length > 0 && (
            <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Disciplina</th>
                  <th>Tipo</th>
                  <th>Créditos</th>
                  <th>Vagas</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {disciplinas.map((d) => {
                  const matriculado = idsAtivos.has(d.id);
                  const lotada = d.inscritos >= d.vagasMaximas;
                  return (
                    <tr key={d.id}>
                      <td>{d.nome}</td>
                      <td>{ROTULO_TIPO[d.tipo] || d.tipo}</td>
                      <td>{d.creditos}</td>
                      <td>
                        <div className="vagas">
                          {d.inscritos}/{d.vagasMaximas}
                          <div className={lotada ? "vagas-barra cheia" : "vagas-barra"}>
                            <i
                              style={{
                                width: `${Math.min(100, (d.inscritos / d.vagasMaximas) * 100)}%`,
                              }}
                            />
                          </div>
                        </div>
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
            </div>
            )}
          </section>

          <section className="painel">
            <h2>Minhas matrículas</h2>
            {matriculas.length === 0 ? (
              <p className="vazio">
                Você ainda não tem matrículas. Escolha uma disciplina acima para
                começar.
              </p>
            ) : (
              <div className="tabela-rolagem">
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Disciplina</th>
                    <th>Tipo</th>
                    <th>Situação</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {matriculas.map((m) => (
                    <tr key={m.id}>
                      <td>{m.disciplinaNome}</td>
                      <td>{ROTULO_TIPO[m.tipo] || m.tipo}</td>
                      <td>
                        <span
                          className={`tag ${m.status === "ATIVA" ? "ativa" : "cancelada"}`}
                        >
                          {ROTULO_STATUS[m.status] || m.status}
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
              </div>
            )}
          </section>
        </>
      )}
    </Layout>
  );
}
