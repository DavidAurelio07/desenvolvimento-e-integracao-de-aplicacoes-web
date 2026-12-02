package com.example.sistema_matriculas.dto;

import com.example.sistema_matriculas.model.Disciplina;

public record DisciplinaResponse(
        String id,
        String nome,
        int creditos,
        String tipo,
        String status,
        int inscritos,
        int vagasMaximas,
        String professorNome) {

    public static DisciplinaResponse de(Disciplina d) {
        return new DisciplinaResponse(
                d.getId(),
                d.getNome(),
                d.getCreditos(),
                d.getTipo() != null ? d.getTipo().name() : null,
                d.getStatus() != null ? d.getStatus().name() : null,
                d.getInscritos(),
                d.getVagasMaximas(),
                d.getProfessor() != null ? d.getProfessor().getNome() : null);
    }
}
