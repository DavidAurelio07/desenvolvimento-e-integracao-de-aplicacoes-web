package com.example.sistema_matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.example.sistema_matriculas.dto.UsuarioRequest;
import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.repository.AlunoRepository;
import com.example.sistema_matriculas.repository.CursoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock AlunoRepository alunoRepository;
    @Mock CursoRepository cursoRepository;
    @Mock DisciplinaRepository disciplinaRepository;
    @Mock MatriculaRepository matriculaRepository;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks UsuarioService service;

    @Test
    void naoPermiteLoginDuplicado() {
        when(usuarioRepository.existsByLogin("joao")).thenReturn(true);

        UsuarioRequest req = new UsuarioRequest("Joao", "joao", "123456", "PROFESSOR", null);
        assertThrows(RegraNegocioException.class, () -> service.cadastrar(req));
    }

    @Test
    void papelInvalidoLancaExcecao() {
        when(usuarioRepository.existsByLogin("x")).thenReturn(false);

        UsuarioRequest req = new UsuarioRequest("X", "x", "123456", "DIRETOR", null);
        assertThrows(RegraNegocioException.class, () -> service.cadastrar(req));
    }

    @Test
    void alunoRecebeNumeroDeMatriculaESenhaComHash() {
        when(usuarioRepository.existsByLogin("aluno")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("HASH");
        lenient().when(alunoRepository.count()).thenReturn(0L);
        lenient().when(alunoRepository.findByNumeroMatricula(anyString()))
                .thenReturn(java.util.Optional.empty());
        // save devolve o proprio usuario
        when(usuarioRepository.save(org.mockito.ArgumentMatchers.any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UsuarioRequest req = new UsuarioRequest("Aluno Novo", "aluno", "123456", "ALUNO", null);
        Usuario criado = service.cadastrar(req);

        Aluno aluno = assertInstanceOf(Aluno.class, criado);
        assertNotNull(aluno.getNumeroMatricula());
        assertEquals("HASH", aluno.getSenhaHash());
        assertTrue(!"123456".equals(aluno.getSenhaHash()), "senhaHash nao deve ser o texto puro");
    }
}
