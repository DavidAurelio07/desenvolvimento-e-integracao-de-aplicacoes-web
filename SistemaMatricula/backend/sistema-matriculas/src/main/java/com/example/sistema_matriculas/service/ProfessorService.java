package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Consultas disponiveis ao professor: suas disciplinas (RN08) e os alunos
 * matriculados em cada uma. A secretaria pode ver todas.
 */
@Service
public class ProfessorService {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioRepository usuarioRepository;

    public ProfessorService(
            DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository,
            UsuarioRepository usuarioRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Disciplinas visiveis ao usuario: todas para a secretaria; so as suas para o professor. */
    public List<Disciplina> disciplinasVisiveis(String login) {
        Usuario usuario = buscarUsuario(login);
        if (usuario instanceof Professor professor) {
            return disciplinaRepository.findByProfessor(professor);
        }
        // Secretaria (ou outro papel autorizado) ve todas.
        return disciplinaRepository.findAll();
    }

    public List<Aluno> consultarAlunosPorDisciplina(String login, String disciplinaId) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));

        Usuario usuario = buscarUsuario(login);
        if (usuario instanceof Professor professor) {
            boolean ehDoProfessor = disciplina.getProfessor() != null
                    && disciplina.getProfessor().getId() != null
                    && disciplina.getProfessor().getId().equals(professor.getId());
            if (!ehDoProfessor) {
                throw new RegraNegocioException("Esta disciplina nao pertence ao professor autenticado.");
            }
        }

        return matriculaRepository.findByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA)
                .stream()
                .map(Matricula::getAluno)
                .toList();
    }

    private Usuario buscarUsuario(String login) {
        return usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new RegraNegocioException("Usuario autenticado nao encontrado."));
    }
}
