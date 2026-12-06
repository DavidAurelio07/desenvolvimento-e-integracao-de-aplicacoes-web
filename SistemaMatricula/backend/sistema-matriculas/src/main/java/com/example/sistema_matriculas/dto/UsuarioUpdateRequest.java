package com.example.sistema_matriculas.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Edicao de usuario pela secretaria. A senha e opcional: se vier em branco,
 * mantem a senha atual (a validacao de tamanho minimo e feita no servico).
 * O papel nao e alterado na edicao.
 */
public record UsuarioUpdateRequest(
        @NotBlank(message = "O nome e obrigatorio") String nome,
        String senha,
        String cursoId) {
}
