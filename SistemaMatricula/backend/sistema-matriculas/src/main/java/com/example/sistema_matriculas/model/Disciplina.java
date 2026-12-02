package com.example.sistema_matriculas.model;

import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "disciplinas")
public class Disciplina {

    @Id
    private String id;

    private String nome;
    private int creditos;
    private TipoDisciplina tipo;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
    private int vagasMaximas = 60;
    private int minimoAlunos = 3;

    /** Numero de alunos atualmente matriculados (matriculas ativas). */
    private int inscritos = 0;

    @DBRef
    private Curso curso;

    @DBRef
    private Professor professor;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public TipoDisciplina getTipo() { return tipo; }
    public void setTipo(TipoDisciplina tipo) { this.tipo = tipo; }
    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }
    public int getVagasMaximas() { return vagasMaximas; }
    public void setVagasMaximas(int vagasMaximas) { this.vagasMaximas = vagasMaximas; }
    public int getMinimoAlunos() { return minimoAlunos; }
    public void setMinimoAlunos(int minimoAlunos) { this.minimoAlunos = minimoAlunos; }
    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }
    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor professor) { this.professor = professor; }

    public int totalInscritos() {
        return inscritos;
    }

    /** RN05: a disciplina esta lotada quando atinge o maximo de vagas. */
    public boolean estaLotada() {
        return inscritos >= vagasMaximas;
    }

    /** RN06: a disciplina atingiu o minimo de alunos para ser ativada. */
    public boolean atingiuMinimo() {
        return inscritos >= minimoAlunos;
    }

    public void adicionarInscrito() {
        this.inscritos++;
    }

    public void removerInscrito() {
        if (this.inscritos > 0) {
            this.inscritos--;
        }
    }

    public void ativar() {
        this.status = StatusDisciplina.ATIVA;
    }

    public void cancelar() {
        this.status = StatusDisciplina.CANCELADA;
    }
}
