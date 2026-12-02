package com.example.sistema_matriculas.service;

/**
 * Lancada quando uma regra de negocio do sistema de matriculas e violada
 * (periodo fechado, limites de disciplinas, disciplina lotada, etc.).
 */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
