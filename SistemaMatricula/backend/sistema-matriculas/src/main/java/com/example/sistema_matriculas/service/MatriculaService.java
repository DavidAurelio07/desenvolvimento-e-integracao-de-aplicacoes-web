package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final CurriculoRepository curriculoRepository;
    private final NotificadorCobranca notificadorCobranca;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            DisciplinaRepository disciplinaRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            CurriculoRepository curriculoRepository,
            NotificadorCobranca notificadorCobranca) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.curriculoRepository = curriculoRepository;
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

        atualizarInscritos(disciplina, semestre);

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
            atualizarInscritos(disciplina, matricula.getSemestre());
        }
    }

    public void validarRegras(Aluno aluno, Disciplina disciplina, Semestre semestre) {
        // RN04: periodo de matriculas precisa estar aberto.
        exigirPeriodoAberto(semestre);

        // Disciplina cancelada nao aceita matricula.
        if (disciplina.getStatus() == StatusDisciplina.CANCELADA) {
            throw new RegraNegocioException("Disciplina cancelada.");
        }

        // A disciplina precisa pertencer ao curriculo do semestre.
        if (!disciplinaNoCurriculo(disciplina, semestre)) {
            throw new RegraNegocioException("Disciplina fora do curriculo do semestre.");
        }

        // RN05: disciplina nao pode estar lotada (por semestre).
        long inscritosNoSemestre = matriculaRepository
                .countByDisciplinaAndSemestreAndStatus(disciplina, semestre, StatusMatricula.ATIVA);
        if (inscritosNoSemestre >= disciplina.getVagasMaximas()) {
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
     * Resultado do processamento do fim do periodo (RN06): quantas disciplinas
     * foram ativadas e quantas foram canceladas.
     */
    public record ResultadoEncerramento(int ativadas, int canceladas) {}

    /**
     * RN06: encerra o periodo do semestre. Considera apenas as disciplinas do
     * curriculo do semestre e apenas as matriculas daquele semestre. Disciplina
     * com pelo menos o minimo de alunos ATIVOS e ativada; as demais sao
     * canceladas (junto das suas matriculas do semestre). Ao final, marca o
     * periodo como encerrado.
     */
    public ResultadoEncerramento processarFimDoPeriodo(PeriodoMatricula periodo) {
        if (periodo.isEncerrado()) {
            throw new RegraNegocioException("Periodo ja encerrado.");
        }

        Semestre semestre = periodo.getSemestre();
        List<Disciplina> disciplinas = disciplinasDoSemestre(semestre);

        int ativadas = 0;
        int canceladas = 0;
        for (Disciplina disciplina : disciplinas) {
            long ativas = matriculaRepository
                    .countByDisciplinaAndSemestreAndStatus(disciplina, semestre, StatusMatricula.ATIVA);
            disciplina.setInscritos((int) ativas);

            if (ativas >= disciplina.getMinimoAlunos()) {
                disciplina.ativar();
                ativadas++;
            } else {
                disciplina.cancelar();
                cancelarMatriculasDa(disciplina, semestre);
                disciplina.setInscritos(0);
                canceladas++;
            }
            disciplinaRepository.save(disciplina);
        }

        periodo.setEncerrado(true);
        periodoMatriculaRepository.save(periodo);

        return new ResultadoEncerramento(ativadas, canceladas);
    }

    private void cancelarMatriculasDa(Disciplina disciplina, Semestre semestre) {
        List<Matricula> matriculas = matriculaRepository
                .findByDisciplinaAndSemestreAndStatus(disciplina, semestre, StatusMatricula.ATIVA);
        for (Matricula m : matriculas) {
            m.cancelar();
            matriculaRepository.save(m);
        }
    }

    /** Recalcula o campo inscritos da disciplina a partir das matriculas ATIVAS do semestre. */
    private void atualizarInscritos(Disciplina disciplina, Semestre semestre) {
        long ativas = matriculaRepository
                .countByDisciplinaAndSemestreAndStatus(disciplina, semestre, StatusMatricula.ATIVA);
        disciplina.setInscritos((int) ativas);
        disciplinaRepository.save(disciplina);
    }

    /** Disciplinas do curriculo do semestre; se nao houver curriculo, lista vazia. */
    private List<Disciplina> disciplinasDoSemestre(Semestre semestre) {
        return curriculoRepository.findBySemestre(semestre)
                .map(Curriculo::getDisciplinas)
                .orElseGet(ArrayList::new);
    }

    private boolean disciplinaNoCurriculo(Disciplina disciplina, Semestre semestre) {
        return disciplinasDoSemestre(semestre).stream()
                .anyMatch(d -> d.getId() != null && d.getId().equals(disciplina.getId()));
    }

    private void exigirPeriodoAberto(Semestre semestre) {
        PeriodoMatricula periodo = periodoMatriculaRepository.findBySemestre(semestre)
                .orElseThrow(() -> new RegraNegocioException("Nao ha periodo de matriculas para o semestre."));
        if (periodo.isEncerrado()) {
            throw new RegraNegocioException("Periodo ja encerrado.");
        }
        if (!periodo.estaAberto()) {
            throw new RegraNegocioException("Fora do periodo de matriculas.");
        }
    }
}
