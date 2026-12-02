package com.example.sistema_matriculas.dto;

import com.example.sistema_matriculas.model.Matricula;
import java.time.LocalDateTime;

public record MatriculaResponse(
        String id,
        String disciplinaId,
        String disciplinaNome,
        String tipo,
        String status,
        LocalDateTime dataMatricula) {

    public static MatriculaResponse de(Matricula m) {
        return new MatriculaResponse(
                m.getId(),
                m.getDisciplina() != null ? m.getDisciplina().getId() : null,
                m.getDisciplina() != null ? m.getDisciplina().getNome() : null,
                m.getTipo() != null ? m.getTipo().name() : null,
                m.getStatus() != null ? m.getStatus().name() : null,
                m.getDataMatricula());
    }
}
