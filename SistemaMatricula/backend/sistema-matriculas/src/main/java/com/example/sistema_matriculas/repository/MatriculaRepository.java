package com.example.sistema_matriculas.repository;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAluno(Aluno aluno);

    List<Matricula> findByAlunoAndSemestre(Aluno aluno, Semestre semestre);

    List<Matricula> findByAlunoAndSemestreAndStatus(Aluno aluno, Semestre semestre, StatusMatricula status);

    List<Matricula> findByDisciplina(Disciplina disciplina);

    List<Matricula> findByDisciplinaAndStatus(Disciplina disciplina, StatusMatricula status);

    List<Matricula> findByDisciplinaAndSemestreAndStatus(Disciplina disciplina, Semestre semestre, StatusMatricula status);

    long countByDisciplinaAndStatus(Disciplina disciplina, StatusMatricula status);

    long countByDisciplinaAndSemestreAndStatus(Disciplina disciplina, Semestre semestre, StatusMatricula status);

    boolean existsByAlunoAndDisciplinaAndStatus(Aluno aluno, Disciplina disciplina, StatusMatricula status);

    boolean existsByDisciplina(Disciplina disciplina);

    boolean existsByAluno(Aluno aluno);
}
