package com.example.sistema_matriculas.controller;

import com.example.sistema_matriculas.dto.AlunoResponse;
import com.example.sistema_matriculas.dto.DisciplinaResponse;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.service.ProfessorService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultas do professor: disciplinas e alunos matriculados em cada uma.
 */
@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final ProfessorService professorService;
    private final DisciplinaRepository disciplinaRepository;

    public ProfessorController(ProfessorService professorService, DisciplinaRepository disciplinaRepository) {
        this.professorService = professorService;
        this.disciplinaRepository = disciplinaRepository;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinas() {
        return disciplinaRepository.findAll().stream()
                .map(DisciplinaResponse::de)
                .toList();
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoResponse> alunosDaDisciplina(@PathVariable String id) {
        return professorService.consultarAlunosPorDisciplina(id).stream()
                .map(AlunoResponse::de)
                .toList();
    }
}
