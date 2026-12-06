package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.dto.UsuarioRequest;
import com.example.sistema_matriculas.dto.UsuarioUpdateRequest;
import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Secretaria;
import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.repository.AlunoRepository;
import com.example.sistema_matriculas.repository.CursoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import java.time.Year;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Cadastro de usuarios feito pela secretaria. Define o papel, valida login
 * unico e, para alunos, gera o numero de matricula automaticamente.
 */
@Service
public class UsuarioService {

    private static final int SENHA_MIN = 6;

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrar(UsuarioRequest req) {
        String login = req.login().trim();
        if (usuarioRepository.existsByLogin(login)) {
            throw new RegraNegocioException("Ja existe um usuario com este login.");
        }

        String papel = req.papel().trim().toUpperCase();
        Usuario usuario = switch (papel) {
            case "ALUNO" -> criarAluno(req);
            case "PROFESSOR" -> new Professor();
            case "SECRETARIA" -> new Secretaria();
            default -> throw new RegraNegocioException(
                    "Papel invalido. Use ALUNO, PROFESSOR ou SECRETARIA.");
        };

        usuario.setNome(req.nome().trim());
        usuario.setLogin(login);
        usuario.setSenhaHash(passwordEncoder.encode(req.senha()));

        return usuarioRepository.save(usuario);
    }

    public Usuario atualizar(String id, UsuarioUpdateRequest req) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuario nao encontrado."));

        usuario.setNome(req.nome().trim());

        if (req.senha() != null && !req.senha().isBlank()) {
            if (req.senha().length() < SENHA_MIN) {
                throw new RegraNegocioException("A senha deve ter ao menos " + SENHA_MIN + " caracteres.");
            }
            usuario.setSenhaHash(passwordEncoder.encode(req.senha()));
        }

        if (usuario instanceof Aluno aluno) {
            if (req.cursoId() != null && !req.cursoId().isBlank()) {
                Curso curso = cursoRepository.findById(req.cursoId())
                        .orElseThrow(() -> new RegraNegocioException("Curso nao encontrado."));
                aluno.setCurso(curso);
            } else {
                aluno.setCurso(null);
            }
        }

        return usuarioRepository.save(usuario);
    }

    public void excluir(String id, String loginSolicitante) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuario nao encontrado."));

        // A secretaria nao pode excluir a si mesma.
        if (usuario.getLogin() != null && usuario.getLogin().equals(loginSolicitante)) {
            throw new RegraNegocioException("Voce nao pode excluir o proprio usuario.");
        }

        if (usuario instanceof Professor professor) {
            if (disciplinaRepository.existsByProfessor(professor)) {
                throw new RegraNegocioException("Professor possui disciplinas vinculadas.");
            }
        }
        if (usuario instanceof Aluno aluno) {
            if (matriculaRepository.existsByAluno(aluno)) {
                throw new RegraNegocioException("Aluno possui matriculas vinculadas.");
            }
        }

        usuarioRepository.delete(usuario);
    }

    private Aluno criarAluno(UsuarioRequest req) {
        Aluno aluno = new Aluno();
        if (req.cursoId() != null && !req.cursoId().isBlank()) {
            Curso curso = cursoRepository.findById(req.cursoId())
                    .orElseThrow(() -> new RegraNegocioException("Curso nao encontrado."));
            aluno.setCurso(curso);
        }
        aluno.setNumeroMatricula(gerarNumeroMatricula());
        return aluno;
    }

    /** Gera matricula no formato ANO + sequencial de 4 digitos (ex.: 20250001). */
    private String gerarNumeroMatricula() {
        int ano = Year.now().getValue();
        long sequencial = alunoRepository.count() + 1;
        String candidato = ano + String.format("%04d", sequencial);
        // Evita colisao caso ja exista (ex.: remocoes anteriores).
        while (alunoRepository.findByNumeroMatricula(candidato).isPresent()) {
            sequencial++;
            candidato = ano + String.format("%04d", sequencial);
        }
        return candidato;
    }
}
