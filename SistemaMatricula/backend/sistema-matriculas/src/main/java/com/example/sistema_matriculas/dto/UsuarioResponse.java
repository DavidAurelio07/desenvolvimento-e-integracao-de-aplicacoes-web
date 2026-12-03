package com.example.sistema_matriculas.dto;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Usuario;

public record UsuarioResponse(
        String id,
        String nome,
        String login,
        String papel,
        String numeroMatricula,
        String cursoNome) {

    public static UsuarioResponse de(Usuario u) {
        String matricula = null;
        String curso = null;
        if (u instanceof Aluno aluno) {
            matricula = aluno.getNumeroMatricula();
            curso = aluno.getCurso() != null ? aluno.getCurso().getNome() : null;
        }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPapel(), matricula, curso);
    }
}
