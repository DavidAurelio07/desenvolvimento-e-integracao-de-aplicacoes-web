package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record CurriculoRequest(
        @NotBlank(message = "O id do semestre e obrigatorio") String semestreId,
        List<String> disciplinaIds) {
}
