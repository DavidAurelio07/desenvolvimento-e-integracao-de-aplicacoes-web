package com.example.sistema_matriculas.controller;

import com.example.sistema_matriculas.dto.AlunoResponse;
import com.example.sistema_matriculas.dto.DisciplinaResponse;
import com.example.sistema_matriculas.service.ProfessorService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultas do professor: suas disciplinas e os alunos matriculados em cada uma.
 * A secretaria tambem acessa estes endpoints e enxerga todas as disciplinas.
 */
@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinas(Principal principal) {
        return professorService.disciplinasVisiveis(principal.getName()).stream()
                .map(DisciplinaResponse::de)
                .toList();
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoResponse> alunosDaDisciplina(@PathVariable String id, Principal principal) {
        return professorService.consultarAlunosPorDisciplina(principal.getName(), id).stream()
                .map(AlunoResponse::de)
                .toList();
    }
}
