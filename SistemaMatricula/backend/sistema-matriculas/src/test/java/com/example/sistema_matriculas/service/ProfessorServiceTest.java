package com.example.sistema_matriculas.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Secretaria;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceTest {

    @Mock DisciplinaRepository disciplinaRepository;
    @Mock MatriculaRepository matriculaRepository;
    @Mock UsuarioRepository usuarioRepository;

    @InjectMocks ProfessorService service;

    private Professor professor1;
    private Disciplina disciplinaDoProfessor2;

    @BeforeEach
    void setup() {
        professor1 = new Professor();
        professor1.setId("p1");
        professor1.setLogin("professor");

        Professor professor2 = new Professor();
        professor2.setId("p2");

        disciplinaDoProfessor2 = new Disciplina();
        disciplinaDoProfessor2.setId("d2");
        disciplinaDoProfessor2.setProfessor(professor2);
    }

    @Test
    void professorNaoAcessaAlunosDeDisciplinaDeOutroProfessor() {
        when(usuarioRepository.findByLogin("professor")).thenReturn(Optional.of(professor1));
        when(disciplinaRepository.findById("d2")).thenReturn(Optional.of(disciplinaDoProfessor2));

        assertThrows(RegraNegocioException.class,
                () -> service.consultarAlunosPorDisciplina("professor", "d2"));
    }

    @Test
    void secretariaAcessaAlunosDeQualquerDisciplina() {
        Secretaria secretaria = new Secretaria();
        secretaria.setId("s1");
        secretaria.setLogin("secretaria");
        when(usuarioRepository.findByLogin("secretaria")).thenReturn(Optional.of(secretaria));
        when(disciplinaRepository.findById("d2")).thenReturn(Optional.of(disciplinaDoProfessor2));
        lenient().when(matriculaRepository
                .findByDisciplinaAndStatus(disciplinaDoProfessor2, StatusMatricula.ATIVA))
                .thenReturn(List.of());

        assertDoesNotThrow(() -> service.consultarAlunosPorDisciplina("secretaria", "d2"));
    }
}
