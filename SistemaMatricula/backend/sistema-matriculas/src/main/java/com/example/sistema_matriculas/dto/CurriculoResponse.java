package com.example.sistema_matriculas.dto;

import com.example.sistema_matriculas.model.Curriculo;
import java.util.List;

public record CurriculoResponse(
        String id,
        String semestreId,
        String semestreRotulo,
        List<String> disciplinaIds,
        List<String> disciplinaNomes) {

    public static CurriculoResponse de(Curriculo c) {
        String semestreId = c.getSemestre() != null ? c.getSemestre().getId() : null;
        String rotulo = c.getSemestre() != null
                ? c.getSemestre().getAno() + "/" + c.getSemestre().getPeriodo()
                : null;
        List<String> ids = c.getDisciplinas().stream()
                .map(d -> d.getId())
                .toList();
        List<String> nomes = c.getDisciplinas().stream()
                .map(d -> d.getNome())
                .toList();
        return new CurriculoResponse(c.getId(), semestreId, rotulo, ids, nomes);
    }
}
