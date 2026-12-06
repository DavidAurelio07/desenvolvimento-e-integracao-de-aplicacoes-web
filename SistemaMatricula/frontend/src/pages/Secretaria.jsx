import { useEffect, useState } from "react";
import { api } from "../api/client";
import Layout from "../components/Layout";
import { ROTULO_TIPO, ROTULO_STATUS, ROTULO_PAPEL } from "../config/app";

export default function Secretaria() {
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [semestres, setSemestres] = useState([]);
  const [periodos, setPeriodos] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [curriculos, setCurriculos] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [mensagem, setMensagem] = useState(null);
  const [erro, setErro] = useState(null);

  // ids em edição (null = criando)
  const [editCurso, setEditCurso] = useState(null);
  const [editDisciplina, setEditDisciplina] = useState(null);
  const [editSemestre, setEditSemestre] = useState(null);
  const [editUsuario, setEditUsuario] = useState(null);

  // Formularios
  const [curso, setCurso] = useState({ nome: "", creditos: 0 });
  const [disciplina, setDisciplina] = useState({
    nome: "",
    creditos: 0,
    tipo: "OBRIGATORIA",
    cursoId: "",
    professorId: "",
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
  const [usuario, setUsuario] = useState({
    nome: "",
    login: "",
    senha: "",
    papel: "ALUNO",
    cursoId: "",
  });
  const [curriculo, setCurriculo] = useState({
    semestreId: "",
    disciplinaIds: [],
  });

  async function carregar() {
    setErro(null);
    try {
      const [c, d, s, p, u, cur, prof] = await Promise.all([
        api.get("/api/secretaria/cursos"),
        api.get("/api/secretaria/disciplinas"),
        api.get("/api/secretaria/semestres"),
        api.get("/api/secretaria/periodos"),
        api.get("/api/secretaria/usuarios"),
        api.get("/api/secretaria/curriculos"),
        api.get("/api/secretaria/professores"),
      ]);
      setCursos(c);
      setDisciplinas(d);
      setSemestres(s);
      setPeriodos(p);
      setUsuarios(u);
      setCurriculos(cur);
      setProfessores(prof);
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

  // ===== Curso: criar/editar/excluir =====
  const salvarCurso = (e) => {
    e.preventDefault();
    const corpo = { nome: curso.nome, creditos: Number(curso.creditos) };
    const req = editCurso
      ? () => api.put(`/api/secretaria/cursos/${editCurso}`, corpo)
      : () => api.post("/api/secretaria/cursos", corpo);
    executar(req, editCurso ? "Curso atualizado." : "Curso criado.").then(() => {
      setCurso({ nome: "", creditos: 0 });
      setEditCurso(null);
    });
  };

  const editarCurso = (c) => {
    setEditCurso(c.id);
    setCurso({ nome: c.nome, creditos: c.creditos });
  };

  const excluirCurso = (id) => {
    if (!window.confirm("Excluir este curso?")) return;
    executar(() => api.del(`/api/secretaria/cursos/${id}`), "Curso excluído.");
  };

  // ===== Disciplina: criar/editar/excluir =====
  const salvarDisciplina = (e) => {
    e.preventDefault();
    const corpo = {
      nome: disciplina.nome,
      creditos: Number(disciplina.creditos),
      tipo: disciplina.tipo,
      cursoId: disciplina.cursoId || null,
      professorId: disciplina.professorId || null,
    };
    const req = editDisciplina
      ? () => api.put(`/api/secretaria/disciplinas/${editDisciplina}`, corpo)
      : () => api.post("/api/secretaria/disciplinas", corpo);
    executar(req, editDisciplina ? "Disciplina atualizada." : "Disciplina criada.").then(() => {
      setDisciplina({ nome: "", creditos: 0, tipo: "OBRIGATORIA", cursoId: "", professorId: "" });
      setEditDisciplina(null);
    });
  };

  const editarDisciplina = (d) => {
    setEditDisciplina(d.id);
    const original = disciplinas.find((x) => x.id === d.id) || d;
    setDisciplina({
      nome: original.nome,
      creditos: original.creditos,
      tipo: original.tipo,
      cursoId: "",
      professorId: original.professorId || "",
    });
  };

  const excluirDisciplina = (id) => {
    if (!window.confirm("Excluir esta disciplina?")) return;
    executar(() => api.del(`/api/secretaria/disciplinas/${id}`), "Disciplina excluída.");
  };

  // ===== Semestre: criar/editar/excluir =====
  const salvarSemestre = (e) => {
    e.preventDefault();
    const corpo = { ano: Number(semestre.ano), periodo: Number(semestre.periodo) };
    const req = editSemestre
      ? () => api.put(`/api/secretaria/semestres/${editSemestre}`, corpo)
      : () => api.post("/api/secretaria/semestres", corpo);
    executar(req, editSemestre ? "Semestre atualizado." : "Semestre criado.").then(() => {
      setEditSemestre(null);
    });
  };

  const editarSemestre = (s) => {
    setEditSemestre(s.id);
    setSemestre({ ano: s.ano, periodo: s.periodo });
  };

  const excluirSemestre = (id) => {
    if (!window.confirm("Excluir este semestre?")) return;
    executar(() => api.del(`/api/secretaria/semestres/${id}`), "Semestre excluído.");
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

  // Situação de um período: Encerrado, Aberto ou Fora do prazo.
  function situacaoPeriodo(p) {
    if (p.encerrado) return "Encerrado";
    const hoje = new Date().toISOString().slice(0, 10);
    if (p.dataInicio <= hoje && hoje <= p.dataFim) return "Aberto";
    return "Fora do prazo";
  }

  const encerrarPeriodo = async (id) => {
    const ok = window.confirm(
      "Encerrar o período? Disciplinas com menos de 3 alunos matriculados serão canceladas. Esta ação não pode ser desfeita.",
    );
    if (!ok) return;
    limpar();
    try {
      const r = await api.post(`/api/secretaria/periodos/${id}/encerrar`);
      setMensagem(
        `Período encerrado. ${r.ativadas} disciplina(s) ativada(s), ${r.canceladas} cancelada(s).`,
      );
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  };

  const reabrirDisciplina = (id) =>
    executar(
      () => api.post(`/api/secretaria/disciplinas/${id}/reabrir`),
      "Disciplina reaberta.",
    );

  function alternarDisciplinaCurriculo(id) {
    setCurriculo((c) => {
      const marcada = c.disciplinaIds.includes(id);
      return {
        ...c,
        disciplinaIds: marcada
          ? c.disciplinaIds.filter((x) => x !== id)
          : [...c.disciplinaIds, id],
      };
    });
  }

  // Ao escolher um semestre no currículo, pré-carrega as disciplinas já incluídas.
  function selecionarSemestreCurriculo(semestreId) {
    const existente = curriculos.find((c) => c.semestreId === semestreId);
    setCurriculo({
      semestreId,
      disciplinaIds: existente ? existente.disciplinaIds : [],
    });
  }

  const gerarCurriculo = (e) => {
    e.preventDefault();
    executar(
      () => api.post("/api/secretaria/curriculos", {
        semestreId: curriculo.semestreId,
        disciplinaIds: curriculo.disciplinaIds,
      }),
      "Currículo do semestre salvo.",
    );
  };

  const salvarUsuario = (e) => {
    e.preventDefault();
    const req = editUsuario
      ? () => api.put(`/api/secretaria/usuarios/${editUsuario}`, {
          nome: usuario.nome,
          senha: usuario.senha || null,
          cursoId: usuario.papel === "ALUNO" ? usuario.cursoId || null : null,
        })
      : () => api.post("/api/secretaria/usuarios", {
          nome: usuario.nome,
          login: usuario.login,
          senha: usuario.senha,
          papel: usuario.papel,
          cursoId: usuario.papel === "ALUNO" ? usuario.cursoId || null : null,
        });
    executar(req, editUsuario ? "Usuário atualizado." : "Usuário cadastrado.").then(() => {
      setUsuario({ nome: "", login: "", senha: "", papel: "ALUNO", cursoId: "" });
      setEditUsuario(null);
    });
  };

  const editarUsuario = (u) => {
    setEditUsuario(u.id);
    setUsuario({
      nome: u.nome,
      login: u.login,
      senha: "",
      papel: u.papel,
      cursoId: "",
    });
  };

  const excluirUsuario = (id) => {
    if (!window.confirm("Excluir este usuário?")) return;
    executar(() => api.del(`/api/secretaria/usuarios/${id}`), "Usuário excluído.");
  };

  return (
    <Layout
      titulo="Secretaria"
      descricao="Cadastre cursos, disciplinas e semestres e controle o período de matrículas."
    >
      {mensagem && <p className="aviso-ok">{mensagem}</p>}
      {erro && <p className="erro">{erro}</p>}

      <div className="grid-admin">
        <section className="painel">
          <h2>{editUsuario ? "Editar usuário" : "Novo usuário"}</h2>
          <form onSubmit={salvarUsuario}>
            <label>
              Nome
              <input
                value={usuario.nome}
                onChange={(e) =>
                  setUsuario({ ...usuario, nome: e.target.value })
                }
                required
              />
            </label>
            <label>
              Login
              <input
                value={usuario.login}
                onChange={(e) =>
                  setUsuario({ ...usuario, login: e.target.value })
                }
                required
                disabled={!!editUsuario}
              />
            </label>
            <label>
              Senha {editUsuario && <small>(deixe em branco para manter)</small>}
              <input
                type="password"
                value={usuario.senha}
                onChange={(e) =>
                  setUsuario({ ...usuario, senha: e.target.value })
                }
                required={!editUsuario}
              />
            </label>
            <label>
              Papel
              <select
                value={usuario.papel}
                onChange={(e) =>
                  setUsuario({ ...usuario, papel: e.target.value })
                }
                disabled={!!editUsuario}
              >
                <option value="ALUNO">Aluno</option>
                <option value="PROFESSOR">Professor</option>
                <option value="SECRETARIA">Secretaria</option>
              </select>
            </label>
            {usuario.papel === "ALUNO" && (
              <label>
                Curso
                <select
                  value={usuario.cursoId}
                  onChange={(e) =>
                    setUsuario({ ...usuario, cursoId: e.target.value })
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
            )}
            <button type="submit">
              {editUsuario ? "Salvar alterações" : "Cadastrar usuário"}
            </button>
            {editUsuario && (
              <button
                type="button"
                className="btn-secundario btn-inline"
                onClick={() => {
                  setEditUsuario(null);
                  setUsuario({ nome: "", login: "", senha: "", papel: "ALUNO", cursoId: "" });
                }}
              >
                Cancelar
              </button>
            )}
          </form>
          <p className="dica">
            A matrícula do aluno é gerada automaticamente.
          </p>
        </section>

        <section className="painel">
          <h2>{editCurso ? "Editar curso" : "Novo curso"}</h2>
          <form onSubmit={salvarCurso}>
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
            <button type="submit">{editCurso ? "Salvar" : "Criar curso"}</button>
            {editCurso && (
              <button
                type="button"
                className="btn-secundario btn-inline"
                onClick={() => {
                  setEditCurso(null);
                  setCurso({ nome: "", creditos: 0 });
                }}
              >
                Cancelar
              </button>
            )}
          </form>
          <ul className="lista-simples">
            {cursos.map((c) => (
              <li key={c.id}>
                {c.nome} ({c.creditos} cr.)
                <button className="btn-inline" onClick={() => editarCurso(c)}>
                  Editar
                </button>
                <button
                  className="btn-perigo btn-inline"
                  onClick={() => excluirCurso(c.id)}
                >
                  Excluir
                </button>
              </li>
            ))}
          </ul>
        </section>

        <section className="painel">
          <h2>{editDisciplina ? "Editar disciplina" : "Nova disciplina"}</h2>
          <form onSubmit={salvarDisciplina}>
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
            <label>
              Professor
              <select
                value={disciplina.professorId}
                onChange={(e) =>
                  setDisciplina({ ...disciplina, professorId: e.target.value })
                }
              >
                <option value="">(nenhum)</option>
                {professores.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome}
                  </option>
                ))}
              </select>
            </label>
            <button type="submit">
              {editDisciplina ? "Salvar" : "Criar disciplina"}
            </button>
            {editDisciplina && (
              <button
                type="button"
                className="btn-secundario btn-inline"
                onClick={() => {
                  setEditDisciplina(null);
                  setDisciplina({ nome: "", creditos: 0, tipo: "OBRIGATORIA", cursoId: "", professorId: "" });
                }}
              >
                Cancelar
              </button>
            )}
          </form>
        </section>

        <section className="painel">
          <h2>Novo semestre</h2>
          <form onSubmit={salvarSemestre}>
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
            <button type="submit">{editSemestre ? "Salvar" : "Criar semestre"}</button>
            {editSemestre && (
              <button
                type="button"
                className="btn-secundario btn-inline"
                onClick={() => {
                  setEditSemestre(null);
                  setSemestre({ ano: new Date().getFullYear(), periodo: 1 });
                }}
              >
                Cancelar
              </button>
            )}
          </form>
          <ul className="lista-simples">
            {semestres.map((s) => (
              <li key={s.id}>
                {s.ano}/{s.periodo}
                <button className="btn-inline" onClick={() => editarSemestre(s)}>
                  Editar
                </button>
                <button
                  className="btn-perigo btn-inline"
                  onClick={() => excluirSemestre(s.id)}
                >
                  Excluir
                </button>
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
            {periodos.map((p) => {
              const situacao = situacaoPeriodo(p);
              return (
                <li key={p.id}>
                  {p.dataInicio} a {p.dataFim}{" "}
                  <span className={`tag ${p.encerrado ? "cancelada" : "ativa"}`}>
                    {situacao}
                  </span>
                  <button
                    className="btn-perigo btn-inline"
                    onClick={() => encerrarPeriodo(p.id)}
                    disabled={p.encerrado}
                  >
                    {p.encerrado ? "Encerrado" : "Encerrar"}
                  </button>
                </li>
              );
            })}
          </ul>
        </section>

        <section className="painel">
          <h2>Currículo do semestre</h2>
          <form onSubmit={gerarCurriculo}>
            <label>
              Semestre
              <select
                value={curriculo.semestreId}
                onChange={(e) => selecionarSemestreCurriculo(e.target.value)}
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
            <fieldset className="checkbox-grupo">
              <legend>Disciplinas do currículo</legend>
              {disciplinas.length === 0 && (
                <p className="vazio">Cadastre disciplinas primeiro.</p>
              )}
              {disciplinas.map((d) => (
                <label key={d.id} className="checkbox-item">
                  <input
                    type="checkbox"
                    checked={curriculo.disciplinaIds.includes(d.id)}
                    onChange={() => alternarDisciplinaCurriculo(d.id)}
                  />
                  {d.nome}
                </label>
              ))}
            </fieldset>
            <button type="submit" disabled={!curriculo.semestreId}>
              Salvar currículo
            </button>
          </form>
          <ul className="lista-simples">
            {curriculos.map((c) => (
              <li key={c.id}>
                <strong>{c.semestreRotulo}</strong>: {c.disciplinaNomes.join(", ") || "sem disciplinas"}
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
              <th></th>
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
                <td>
                  {d.status === "CANCELADA" && (
                    <button className="btn-inline" onClick={() => reabrirDisciplina(d.id)}>
                      Reabrir
                    </button>
                  )}
                  <button className="btn-inline" onClick={() => editarDisciplina(d)}>
                    Editar
                  </button>
                  <button
                    className="btn-perigo btn-inline"
                    onClick={() => excluirDisciplina(d.id)}
                  >
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      </section>

      <section className="painel">
        <h2>Usuários cadastrados</h2>
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Login</th>
                <th>Papel</th>
                <th>Matrícula</th>
                <th>Curso</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {usuarios.map((u) => (
                <tr key={u.id}>
                  <td>{u.nome}</td>
                  <td>{u.login}</td>
                  <td>{ROTULO_PAPEL[u.papel] || u.papel}</td>
                  <td>{u.numeroMatricula || "—"}</td>
                  <td>{u.cursoNome || "—"}</td>
                  <td>
                    <button className="btn-inline" onClick={() => editarUsuario(u)}>
                      Editar
                    </button>
                    <button
                      className="btn-perigo btn-inline"
                      onClick={() => excluirUsuario(u.id)}
                    >
                      Excluir
                    </button>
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
