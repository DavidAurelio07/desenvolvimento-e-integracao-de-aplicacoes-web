package com.example.sistema_matriculas.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
 * Testes das regras de negocio de matricula (RN03, RN04 e RN05) usando mocks,
 * sem necessidade de banco de dados.
 */
@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    @Mock MatriculaRepository matriculaRepository;
    @Mock DisciplinaRepository disciplinaRepository;
    @Mock PeriodoMatriculaRepository periodoMatriculaRepository;
    @Mock NotificadorCobranca notificadorCobranca;

    @InjectMocks MatriculaService service;

    private Aluno aluno;
    private Semestre semestre;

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
        when(periodoMatriculaRepository.findBySemestre(semestre)).thenReturn(Optional.of(periodo));
    }

    private Disciplina disciplina(TipoDisciplina tipo, int inscritos) {
        Disciplina d = new Disciplina();
        d.setId("d-" + tipo + "-" + inscritos);
        d.setNome("Disciplina");
        d.setTipo(tipo);
        d.setInscritos(inscritos);
        return d;
    }

    @Test
    void rn05_naoPermiteMatricularEmDisciplinaLotada() {
        Disciplina lotada = disciplina(TipoDisciplina.OBRIGATORIA, 60);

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

        Disciplina d = disciplina(TipoDisciplina.OBRIGATORIA, 0);
        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, d, semestre));
    }

    @Test
    void rn03_naoPermiteMaisDeQuatroObrigatorias() {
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

        Disciplina quinta = disciplina(TipoDisciplina.OBRIGATORIA, 0);
        assertThrows(RegraNegocioException.class,
                () -> service.validarRegras(aluno, quinta, semestre));
    }

    @Test
    void rn03_permiteAteQuatroObrigatorias() {
        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA))
                .thenReturn(new ArrayList<>());
        when(matriculaRepository.existsByAlunoAndDisciplinaAndStatus(any(), any(), any()))
                .thenReturn(false);

        Disciplina primeira = disciplina(TipoDisciplina.OBRIGATORIA, 0);
        assertDoesNotThrow(() -> service.validarRegras(aluno, primeira, semestre));
    }
}
