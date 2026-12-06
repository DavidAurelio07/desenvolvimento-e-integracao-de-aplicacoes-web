package com.example.sistema_matriculas.repository;

import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Semestre;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {

    Optional<Curriculo> findBySemestre(Semestre semestre);

    boolean existsBySemestre(Semestre semestre);

    boolean existsByDisciplinasContaining(Disciplina disciplina);
}
