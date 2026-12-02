package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Regras de negocio de matricula:
 * RN03 - limite de 4 disciplinas obrigatorias + 2 optativas por semestre;
 * RN04 - matricula/cancelamento apenas com periodo aberto;
 * RN05 - no maximo 60 alunos por disciplina;
 * RN06 - no fim do periodo, disciplina com >= 3 alunos fica ativa, senao e cancelada;
 * RN07 - apos a matricula, o sistema de cobranca e notificado.
 */
@Service
public class MatriculaService {

    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PeriodoMatriculaRepository periodoMatriculaRepository;
    private final NotificadorCobranca notificadorCobranca;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            DisciplinaRepository disciplinaRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            NotificadorCobranca notificadorCobranca) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.notificadorCobranca = notificadorCobranca;
    }

    public Matricula matricular(Aluno aluno, Disciplina disciplina, Semestre semestre) {
        validarRegras(aluno, disciplina, semestre);

        Matricula matricula = new Matricula();
        matricula.setAluno(aluno);
        matricula.setDisciplina(disciplina);
        matricula.setSemestre(semestre);
        matricula.setTipo(disciplina.getTipo());
        matricula.setStatus(StatusMatricula.ATIVA);
        matricula.setDataMatricula(LocalDateTime.now());

        Matricula salva = matriculaRepository.save(matricula);

        disciplina.adicionarInscrito();
        disciplinaRepository.save(disciplina);

        // RN07: notifica o sistema de cobranca com as matriculas do semestre.
        List<Matricula> ativasNoSemestre = matriculaRepository
                .findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA);
        notificadorCobranca.notificarMatricula(aluno, semestre, ativasNoSemestre);

        return salva;
    }

    public void cancelar(Matricula matricula) {
        if (matricula.getStatus() == StatusMatricula.CANCELADA) {
            return;
        }
        // RN04: so permite cancelar com o periodo aberto.
        exigirPeriodoAberto(matricula.getSemestre());

        matricula.cancelar();
        matriculaRepository.save(matricula);

        Disciplina disciplina = matricula.getDisciplina();
        if (disciplina != null) {
            disciplina.removerInscrito();
            disciplinaRepository.save(disciplina);
        }
    }

    public void validarRegras(Aluno aluno, Disciplina disciplina, Semestre semestre) {
        // RN04: periodo de matriculas precisa estar aberto.
        exigirPeriodoAberto(semestre);

        // RN05: disciplina nao pode estar lotada.
        if (disciplina.estaLotada()) {
            throw new RegraNegocioException("Disciplina lotada (limite de " + disciplina.getVagasMaximas() + " alunos).");
        }

        // Nao permite matricula duplicada na mesma disciplina.
        if (matriculaRepository.existsByAlunoAndDisciplinaAndStatus(aluno, disciplina, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Aluno ja matriculado nesta disciplina.");
        }

        // RN03: limite de obrigatorias e optativas no semestre.
        List<Matricula> ativas = matriculaRepository
                .findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA);

        long obrigatorias = ativas.stream()
                .filter(m -> m.getTipo() == TipoDisciplina.OBRIGATORIA)
                .count();
        long optativas = ativas.stream()
                .filter(m -> m.getTipo() == TipoDisciplina.OPTATIVA)
                .count();

        if (disciplina.getTipo() == TipoDisciplina.OBRIGATORIA && obrigatorias >= MAX_OBRIGATORIAS) {
            throw new RegraNegocioException("Limite de " + MAX_OBRIGATORIAS + " disciplinas obrigatorias atingido.");
        }
        if (disciplina.getTipo() == TipoDisciplina.OPTATIVA && optativas >= MAX_OPTATIVAS) {
            throw new RegraNegocioException("Limite de " + MAX_OPTATIVAS + " disciplinas optativas atingido.");
        }
    }

    /**
     * RN06: encerra o periodo. Disciplinas com pelo menos o minimo de alunos
     * sao ativadas; as demais sao canceladas e suas matriculas tambem.
     */
    public void processarFimDoPeriodo(PeriodoMatricula periodo) {
        Semestre semestre = periodo.getSemestre();
        List<Disciplina> disciplinas = disciplinaRepository.findAll();

        for (Disciplina disciplina : disciplinas) {
            if (disciplina.atingiuMinimo()) {
                disciplina.ativar();
            } else {
                disciplina.cancelar();
                cancelarMatriculasDa(disciplina, semestre);
            }
            disciplinaRepository.save(disciplina);
        }
    }

    private void cancelarMatriculasDa(Disciplina disciplina, Semestre semestre) {
        List<Matricula> matriculas = matriculaRepository
                .findByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA);
        for (Matricula m : matriculas) {
            m.cancelar();
            matriculaRepository.save(m);
        }
        disciplina.setInscritos(0);
    }

    private void exigirPeriodoAberto(Semestre semestre) {
        PeriodoMatricula periodo = periodoMatriculaRepository.findBySemestre(semestre)
                .orElseThrow(() -> new RegraNegocioException("Nao ha periodo de matriculas para o semestre."));
        if (!periodo.estaAberto()) {
            throw new RegraNegocioException("Fora do periodo de matriculas.");
        }
    }
}
