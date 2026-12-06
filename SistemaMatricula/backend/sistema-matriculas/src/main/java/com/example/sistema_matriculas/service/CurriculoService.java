package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * UC06 - geracao do curriculo de cada semestre pela secretaria. Mantem um
 * unico curriculo por semestre; ao regerar, substitui a lista de disciplinas.
 */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PeriodoMatriculaRepository periodoMatriculaRepository;

    public CurriculoService(
            CurriculoRepository curriculoRepository,
            DisciplinaRepository disciplinaRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository) {
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
    }

    public Curriculo gerarCurriculo(Semestre semestre, List<Disciplina> disciplinas) {
        // Nao permite alterar o curriculo de um semestre cujo periodo foi encerrado.
        periodoMatriculaRepository.findBySemestre(semestre).ifPresent(p -> {
            if (p.isEncerrado()) {
                throw new RegraNegocioException(
                        "O periodo deste semestre ja foi encerrado; o curriculo nao pode ser alterado.");
            }
        });

        Curriculo curriculo = curriculoRepository.findBySemestre(semestre)
                .orElseGet(Curriculo::new);
        curriculo.setSemestre(semestre);

        List<Disciplina> novas = new ArrayList<>();
        for (Disciplina d : disciplinas) {
            // Ao incluir no curriculo, reabre disciplina que estava cancelada.
            if (d.getStatus() == StatusDisciplina.CANCELADA) {
                d.setStatus(StatusDisciplina.ABERTA);
                disciplinaRepository.save(d);
            }
            novas.add(d);
        }
        curriculo.setDisciplinas(novas);

        return curriculoRepository.save(curriculo);
    }
}
