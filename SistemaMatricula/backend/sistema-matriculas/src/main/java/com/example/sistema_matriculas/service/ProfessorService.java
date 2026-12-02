package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Consultas disponiveis ao professor: alunos matriculados em cada disciplina.
 */
@Service
public class ProfessorService {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;

    public ProfessorService(DisciplinaRepository disciplinaRepository, MatriculaRepository matriculaRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<Aluno> consultarAlunosPorDisciplina(String disciplinaId) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));
        return matriculaRepository.findByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA)
                .stream()
                .map(Matricula::getAluno)
                .toList();
    }
}
