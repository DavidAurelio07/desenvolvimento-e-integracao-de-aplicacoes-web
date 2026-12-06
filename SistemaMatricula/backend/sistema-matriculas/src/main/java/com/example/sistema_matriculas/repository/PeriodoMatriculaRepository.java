package com.example.sistema_matriculas.repository;

import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Semestre;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {

    Optional<PeriodoMatricula> findBySemestre(Semestre semestre);

    boolean existsBySemestre(Semestre semestre);
}
