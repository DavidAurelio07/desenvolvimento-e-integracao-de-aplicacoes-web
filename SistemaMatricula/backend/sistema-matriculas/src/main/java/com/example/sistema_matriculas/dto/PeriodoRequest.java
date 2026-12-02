package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PeriodoRequest(
        @NotBlank(message = "O id do semestre e obrigatorio") String semestreId,
        @NotNull(message = "A data de inicio e obrigatoria") LocalDate dataInicio,
        @NotNull(message = "A data de fim e obrigatoria") LocalDate dataFim) {
}
