package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.Positive;

public record SemestreRequest(
        @Positive(message = "O ano deve ser positivo") int ano,
        @Positive(message = "O periodo deve ser positivo") int periodo) {
}
