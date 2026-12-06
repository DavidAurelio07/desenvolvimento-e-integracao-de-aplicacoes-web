package com.example.sistema_matriculas.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes das regras de negocio de matricula (RN03, RN04, RN05 e RN06) usando
 * mocks, sem necessidade de banco de dados.
 */
@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    @Mock MatriculaRepository matriculaRepository;
    @Mock DisciplinaRepository disciplinaRepository;
    @Mock PeriodoMatriculaRepository periodoMatriculaRepository;
    @Mock CurriculoRepository curriculoRepository;
    @Mock NotificadorCobranca notificadorCobranca;

    @InjectMocks MatriculaService service;

    private Aluno aluno;
    private Semestre semestre;
    private Curriculo curriculo;

    @BeforeEach
    void setup() {
        aluno = new Aluno();
        aluno.setId("a1");
        aluno.setNome("Aluno Teste");

        semestre = new Semestre();
        semestre.setId("s1");

        // RN04: por padrao o periodo esta aberto nos testes.
        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setSemestre(semestre);
        periodo.setDataInicio(LocalDate.now().minusDays(1));
        periodo.setDataFim(LocalDate.now().plusDays(1));
        lenient().when(periodoMatriculaRepository.findBySemestre(semestre))
                .thenReturn(Optional.of(periodo));

        // Curriculo do semestre (preenchido nos testes conforme necessario).
        curriculo = new Curriculo();
        curriculo.setSemestre(semestre);
        lenient().when(curriculoRepository.findBySemestre(semestre))
                .thenReturn(Optional.of(curriculo));
    }

    private Disciplina disciplina(String id, TipoDisciplina tipo, int inscritos) {
        Disciplina d = new Disciplina();
        d.setId(id);
        d.setNome("Disciplina " + id);
        d.setTipo(tipo);
        d.setInscritos(inscritos);
        curriculo.getDisciplinas().add(d);
        return d;
    }

    @Test
    void rn05_naoPermiteMatricularEmDisciplinaLotada() {
        Disciplina lotada = disciplina("d1", TipoDisciplina.OBRIGATORIA, 60);
        when(matriculaRepository.countByDisciplinaAndSemestreAndStatus(lotada, semestre, StatusMatricula.ATIVA))
                .thenReturn(60L);

        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, lotada, semestre));
    }

    @Test
    void rn04_naoPermiteMatricularComPeriodoFechado() {
        PeriodoMatricula fechado = new PeriodoMatricula();
        fechado.setSemestre(semestre);
        fechado.setDataInicio(LocalDate.now().minusDays(10));
        fechado.setDataFim(LocalDate.now().minusDays(5));
        when(periodoMatriculaRepository.findBySemestre(semestre)).thenReturn(Optional.of(fechado));

        Disciplina d = disciplina("d1", TipoDisciplina.OBRIGATORIA, 0);
        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, d, semestre));
    }

    @Test
    void rn03_naoPermiteMaisDeQuatroObrigatorias() {
        Disciplina quinta = disciplina("d5", TipoDisciplina.OBRIGATORIA, 0);

        List<Matricula> jaMatriculadas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Matricula m = new Matricula();
            m.setTipo(TipoDisciplina.OBRIGATORIA);
            jaMatriculadas.add(m);
        }
        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA))
                .thenReturn(jaMatriculadas);
        when(matriculaRepository.existsByAlunoAndDisciplinaAndStatus(any(), any(), any()))
                .thenReturn(false);

        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, quinta, semestre));
    }

    @Test
    void rn03_permiteAteQuatroObrigatorias() {
        Disciplina primeira = disciplina("d1", TipoDisciplina.OBRIGATORIA, 0);

        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA))
                .thenReturn(new ArrayList<>());
        when(matriculaRepository.existsByAlunoAndDisciplinaAndStatus(any(), any(), any()))
                .thenReturn(false);

        assertDoesNotThrow(() -> service.validarRegras(aluno, primeira, semestre));
    }

    @Test
    void naoPermiteMatricularEmDisciplinaCancelada() {
        Disciplina cancelada = disciplina("d1", TipoDisciplina.OBRIGATORIA, 0);
        cancelada.setStatus(StatusDisciplina.CANCELADA);

        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, cancelada, semestre));
    }

    @Test
    void naoPermiteMatricularForaDoCurriculo() {
        // Disciplina que NAO esta no curriculo do semestre.
        Disciplina fora = new Disciplina();
        fora.setId("x1");
        fora.setNome("Fora do curriculo");
        fora.setTipo(TipoDisciplina.OPTATIVA);

        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, fora, semestre));
    }

    @Test
    void rn06_ativaDisciplinaComMinimoECancelaAsDemais() {
        Disciplina comAlunos = disciplina("d1", TipoDisciplina.OBRIGATORIA, 3);
        comAlunos.setMinimoAlunos(3);
        Disciplina semAlunos = disciplina("d2", TipoDisciplina.OPTATIVA, 1);
        semAlunos.setMinimoAlunos(3);

        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setSemestre(semestre);
        periodo.setDataInicio(LocalDate.now().minusDays(2));
        periodo.setDataFim(LocalDate.now().plusDays(2));

        when(matriculaRepository.countByDisciplinaAndSemestreAndStatus(comAlunos, semestre, StatusMatricula.ATIVA))
                .thenReturn(3L);
        when(matriculaRepository.countByDisciplinaAndSemestreAndStatus(semAlunos, semestre, StatusMatricula.ATIVA))
                .thenReturn(1L);
        when(matriculaRepository.findByDisciplinaAndSemestreAndStatus(semAlunos, semestre, StatusMatricula.ATIVA))
                .thenReturn(new ArrayList<>());

        MatriculaService.ResultadoEncerramento r = service.processarFimDoPeriodo(periodo);

        org.junit.jupiter.api.Assertions.assertEquals(StatusDisciplina.ATIVA, comAlunos.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(StatusDisciplina.CANCELADA, semAlunos.getStatus());
        org.junit.jupiter.api.Assertions.assertTrue(periodo.isEncerrado());
        org.junit.jupiter.api.Assertions.assertEquals(1, r.ativadas());
        org.junit.jupiter.api.Assertions.assertEquals(1, r.canceladas());
    }

    @Test
    void naoPermiteEncerrarPeriodoDuasVezes() {
        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setSemestre(semestre);
        periodo.setEncerrado(true);

        assertThrows(RegraNegocioException.class,
                () -> service.processarFimDoPeriodo(periodo));
    }

    @Test
    void naoPermiteMatricularAposEncerrado() {
        PeriodoMatricula encerrado = new PeriodoMatricula();
        encerrado.setSemestre(semestre);
        encerrado.setDataInicio(LocalDate.now().minusDays(2));
        encerrado.setDataFim(LocalDate.now().plusDays(2));
        encerrado.setEncerrado(true);
        when(periodoMatriculaRepository.findBySemestre(semestre)).thenReturn(Optional.of(encerrado));

        Disciplina d = disciplina("d1", TipoDisciplina.OBRIGATORIA, 0);
        assertThrows(RegraNegocioException.class,
                () -> service.matricular(aluno, d, semestre));
    }

    @Test
    void naoPermiteCancelarAposEncerrado() {
        PeriodoMatricula encerrado = new PeriodoMatricula();
        encerrado.setSemestre(semestre);
        encerrado.setDataInicio(LocalDate.now().minusDays(2));
        encerrado.setDataFim(LocalDate.now().plusDays(2));
        encerrado.setEncerrado(true);
        when(periodoMatriculaRepository.findBySemestre(semestre)).thenReturn(Optional.of(encerrado));

        Matricula m = new Matricula();
        m.setStatus(StatusMatricula.ATIVA);
        m.setSemestre(semestre);
        assertThrows(RegraNegocioException.class, () -> service.cancelar(m));
    }
}
