package com.example.sistema_matriculas.repository;

import com.example.sistema_matriculas.model.Aluno;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByNumeroMatricula(String numeroMatricula);

    Optional<Aluno> findByLogin(String login);
}
