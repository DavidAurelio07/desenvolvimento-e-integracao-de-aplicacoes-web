package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CursoRequest(
        @NotBlank(message = "O nome do curso e obrigatorio") String nome,
        @Positive(message = "Os creditos devem ser positivos") int creditos) {
}
