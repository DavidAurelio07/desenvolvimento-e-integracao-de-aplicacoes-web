import { useEffect, useState } from "react";
import { api } from "../api/client";
import Layout from "../components/Layout";
import { ROTULO_TIPO, ROTULO_STATUS } from "../config/app";

export default function Secretaria() {
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [semestres, setSemestres] = useState([]);
  const [periodos, setPeriodos] = useState([]);
  const [mensagem, setMensagem] = useState(null);
  const [erro, setErro] = useState(null);

  // Formularios
  const [curso, setCurso] = useState({ nome: "", creditos: 0 });
  const [disciplina, setDisciplina] = useState({
    nome: "",
    creditos: 0,
    tipo: "OBRIGATORIA",
    cursoId: "",
  });
  const [semestre, setSemestre] = useState(() => ({
    ano: new Date().getFullYear(),
    periodo: 1,
  }));
  const [periodo, setPeriodo] = useState({
    semestreId: "",
    dataInicio: "",
    dataFim: "",
  });

  async function carregar() {
    setErro(null);
    try {
      const [c, d, s, p] = await Promise.all([
        api.get("/api/secretaria/cursos"),
        api.get("/api/secretaria/disciplinas"),
        api.get("/api/secretaria/semestres"),
        api.get("/api/secretaria/periodos"),
      ]);
      setCursos(c);
      setDisciplinas(d);
      setSemestres(s);
      setPeriodos(p);
    } catch (err) {
      setErro(err.message);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function limpar() {
    setMensagem(null);
    setErro(null);
  }

  async function executar(acao, msgOk) {
    limpar();
    try {
      await acao();
      setMensagem(msgOk);
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  const criarCurso = (e) => {
    e.preventDefault();
    executar(
      () => api.post("/api/secretaria/cursos", {
        nome: curso.nome,
        creditos: Number(curso.creditos),
      }),
      "Curso criado.",
    ).then(() => setCurso({ nome: "", creditos: 0 }));
  };

  const criarDisciplina = (e) => {
    e.preventDefault();
    executar(
      () => api.post("/api/secretaria/disciplinas", {
        nome: disciplina.nome,
        creditos: Number(disciplina.creditos),
        tipo: disciplina.tipo,
        cursoId: disciplina.cursoId || null,
      }),
      "Disciplina criada.",
    ).then(() =>
      setDisciplina({ nome: "", creditos: 0, tipo: "OBRIGATORIA", cursoId: "" }),
    );
  };

  const criarSemestre = (e) => {
    e.preventDefault();
    executar(
      () => api.post("/api/secretaria/semestres", {
        ano: Number(semestre.ano),
        periodo: Number(semestre.periodo),
      }),
      "Semestre criado.",
    );
  };

  const abrirPeriodo = (e) => {
    e.preventDefault();
    executar(
      () => api.post("/api/secretaria/periodos", {
        semestreId: periodo.semestreId,
        dataInicio: periodo.dataInicio,
        dataFim: periodo.dataFim,
      }),
      "Período de matrículas definido.",
    );
  };

  const encerrarPeriodo = (id) =>
    executar(
      () => api.post(`/api/secretaria/periodos/${id}/encerrar`),
      "Período encerrado. Disciplinas processadas.",
    );

  return (
    <Layout
      titulo="Secretaria"
      descricao="Cadastre cursos, disciplinas e semestres e controle o período de matrículas."
    >
      {mensagem && <p className="aviso-ok">{mensagem}</p>}
      {erro && <p className="erro">{erro}</p>}

      <div className="grid-admin">
        <section className="painel">
          <h2>Novo curso</h2>
          <form onSubmit={criarCurso}>
            <label>
              Nome
              <input
                value={curso.nome}
                onChange={(e) => setCurso({ ...curso, nome: e.target.value })}
                required
              />
            </label>
            <label>
              Créditos
              <input
                type="number"
                min="1"
                value={curso.creditos}
                onChange={(e) =>
                  setCurso({ ...curso, creditos: e.target.value })
                }
                required
              />
            </label>
            <button type="submit">Criar curso</button>
          </form>
          <ul className="lista-simples">
            {cursos.map((c) => (
              <li key={c.id}>
                {c.nome} ({c.creditos} cr.)
              </li>
            ))}
          </ul>
        </section>

        <section className="painel">
          <h2>Nova disciplina</h2>
          <form onSubmit={criarDisciplina}>
            <label>
              Nome
              <input
                value={disciplina.nome}
                onChange={(e) =>
                  setDisciplina({ ...disciplina, nome: e.target.value })
                }
                required
              />
            </label>
            <label>
              Créditos
              <input
                type="number"
                min="1"
                value={disciplina.creditos}
                onChange={(e) =>
                  setDisciplina({ ...disciplina, creditos: e.target.value })
                }
                required
              />
            </label>
            <label>
              Tipo
              <select
                value={disciplina.tipo}
                onChange={(e) =>
                  setDisciplina({ ...disciplina, tipo: e.target.value })
                }
              >
                <option value="OBRIGATORIA">Obrigatória</option>
                <option value="OPTATIVA">Optativa</option>
              </select>
            </label>
            <label>
              Curso
              <select
                value={disciplina.cursoId}
                onChange={(e) =>
                  setDisciplina({ ...disciplina, cursoId: e.target.value })
                }
              >
                <option value="">(nenhum)</option>
                {cursos.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nome}
                  </option>
                ))}
              </select>
            </label>
            <button type="submit">Criar disciplina</button>
          </form>
        </section>

        <section className="painel">
          <h2>Novo semestre</h2>
          <form onSubmit={criarSemestre}>
            <label>
              Ano
              <input
                type="number"
                value={semestre.ano}
                onChange={(e) =>
                  setSemestre({ ...semestre, ano: e.target.value })
                }
                required
              />
            </label>
            <label>
              Período
              <input
                type="number"
                min="1"
                max="2"
                value={semestre.periodo}
                onChange={(e) =>
                  setSemestre({ ...semestre, periodo: e.target.value })
                }
                required
              />
            </label>
            <button type="submit">Criar semestre</button>
          </form>
          <ul className="lista-simples">
            {semestres.map((s) => (
              <li key={s.id}>
                {s.ano}/{s.periodo}
              </li>
            ))}
          </ul>
        </section>

        <section className="painel">
          <h2>Período de matrículas</h2>
          <form onSubmit={abrirPeriodo}>
            <label>
              Semestre
              <select
                value={periodo.semestreId}
                onChange={(e) =>
                  setPeriodo({ ...periodo, semestreId: e.target.value })
                }
                required
              >
                <option value="">Selecione...</option>
                {semestres.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.ano}/{s.periodo}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Início
              <input
                type="date"
                value={periodo.dataInicio}
                onChange={(e) =>
                  setPeriodo({ ...periodo, dataInicio: e.target.value })
                }
                required
              />
            </label>
            <label>
              Fim
              <input
                type="date"
                value={periodo.dataFim}
                onChange={(e) =>
                  setPeriodo({ ...periodo, dataFim: e.target.value })
                }
                required
              />
            </label>
            <button type="submit">Definir período</button>
          </form>
          <ul className="lista-simples">
            {periodos.map((p) => (
              <li key={p.id}>
                {p.dataInicio} a {p.dataFim}
                <button
                  className="btn-perigo btn-inline"
                  onClick={() => encerrarPeriodo(p.id)}
                >
                  Encerrar
                </button>
              </li>
            ))}
          </ul>
        </section>
      </div>

      <section className="painel">
        <h2>Disciplinas cadastradas</h2>
        <div className="tabela-rolagem">
        <table className="tabela">
          <thead>
            <tr>
              <th>Nome</th>
              <th>Tipo</th>
              <th>Status</th>
              <th>Inscritos</th>
            </tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td>{d.nome}</td>
                <td>{ROTULO_TIPO[d.tipo] || d.tipo}</td>
                <td>
                  <span className={`tag ${String(d.status).toLowerCase()}`}>
                    {ROTULO_STATUS[d.status] || d.status}
                  </span>
                </td>
                <td>
                  {d.inscritos}/{d.vagasMaximas}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      </section>
    </Layout>
  );
}
