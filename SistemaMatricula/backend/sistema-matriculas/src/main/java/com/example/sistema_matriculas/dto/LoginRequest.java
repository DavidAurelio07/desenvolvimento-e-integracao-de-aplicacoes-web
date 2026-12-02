package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O login e obrigatorio") String login,
        @NotBlank(message = "A senha e obrigatoria") String senha) {
}
