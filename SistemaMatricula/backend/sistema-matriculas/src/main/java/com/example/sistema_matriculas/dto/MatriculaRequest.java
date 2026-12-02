package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record MatriculaRequest(
        @NotBlank(message = "O id da disciplina e obrigatorio") String disciplinaId,
        @NotBlank(message = "O id do semestre e obrigatorio") String semestreId) {
}
