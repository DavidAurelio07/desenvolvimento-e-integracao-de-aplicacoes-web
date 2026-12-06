package com.example.sistema_matriculas.repository;

import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findByStatus(StatusDisciplina status);

    List<Disciplina> findByProfessor(Professor professor);

    boolean existsByCurso(Curso curso);

    boolean existsByProfessor(Professor professor);
}
