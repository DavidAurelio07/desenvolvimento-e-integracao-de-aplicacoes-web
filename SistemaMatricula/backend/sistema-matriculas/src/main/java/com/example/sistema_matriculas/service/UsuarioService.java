package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.dto.UsuarioRequest;
import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Secretaria;
import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.repository.AlunoRepository;
import com.example.sistema_matriculas.repository.CursoRepository;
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

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            CursoRepository cursoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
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
