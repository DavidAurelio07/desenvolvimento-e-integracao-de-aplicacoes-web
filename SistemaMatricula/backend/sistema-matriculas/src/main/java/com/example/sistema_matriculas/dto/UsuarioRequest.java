package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados para a secretaria cadastrar um usuario.
 * O campo "papel" define o tipo (ALUNO, PROFESSOR ou SECRETARIA).
 * O campo "cursoId" so e usado quando o papel e ALUNO.
 */
public record UsuarioRequest(
        @NotBlank(message = "O nome e obrigatorio") String nome,
        @NotBlank(message = "O login e obrigatorio") String login,
        @NotBlank(message = "A senha e obrigatoria")
        @Size(min = 4, message = "A senha deve ter ao menos 4 caracteres") String senha,
        @NotBlank(message = "O papel e obrigatorio (ALUNO, PROFESSOR ou SECRETARIA)") String papel,
        String cursoId) {
}
