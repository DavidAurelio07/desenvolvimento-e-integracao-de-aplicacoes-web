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
        String professorId,
        String professorNome) {

    public static DisciplinaResponse de(Disciplina d) {
        return de(d, d.getInscritos());
    }

    /** Variante com a contagem de inscritos de um semestre de referencia. */
    public static DisciplinaResponse de(Disciplina d, int inscritosNoSemestre) {
        return new DisciplinaResponse(
                d.getId(),
                d.getNome(),
                d.getCreditos(),
                d.getTipo() != null ? d.getTipo().name() : null,
                d.getStatus() != null ? d.getStatus().name() : null,
                inscritosNoSemestre,
                d.getVagasMaximas(),
                d.getProfessor() != null ? d.getProfessor().getId() : null,
                d.getProfessor() != null ? d.getProfessor().getNome() : null);
    }
}
