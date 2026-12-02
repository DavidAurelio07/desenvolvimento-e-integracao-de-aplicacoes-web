package com.example.sistema_matriculas.dto;

import com.example.sistema_matriculas.model.Aluno;

public record AlunoResponse(String id, String nome, String numeroMatricula) {

    public static AlunoResponse de(Aluno a) {
        return new AlunoResponse(a.getId(), a.getNome(), a.getNumeroMatricula());
    }
}
