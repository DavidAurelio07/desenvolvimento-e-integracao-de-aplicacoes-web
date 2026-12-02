package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequest(
        @NotBlank(message = "O nome da disciplina e obrigatorio") String nome,
        @Positive(message = "Os creditos devem ser positivos") int creditos,
        @NotNull(message = "O tipo e obrigatorio (OBRIGATORIA ou OPTATIVA)") String tipo,
        String cursoId,
        String professorId) {
}
