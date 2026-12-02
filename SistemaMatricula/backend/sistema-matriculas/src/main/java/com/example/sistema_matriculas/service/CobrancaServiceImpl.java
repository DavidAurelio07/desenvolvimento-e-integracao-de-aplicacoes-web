package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.Semestre;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulacao do Sistema de Cobrancas (ator externo). Ao ser notificado,
 * registra quais disciplinas geram cobranca para o aluno no semestre.
 */
@Service
public class CobrancaServiceImpl implements NotificadorCobranca {

    private static final Logger log = LoggerFactory.getLogger(CobrancaServiceImpl.class);

    @Override
    public void notificarMatricula(Aluno aluno, Semestre semestre, List<Matricula> matriculas) {
        int totalCreditos = matriculas.stream()
                .filter(m -> m.getDisciplina() != null)
                .mapToInt(m -> m.getDisciplina().getCreditos())
                .sum();

        log.info("[COBRANCA] Aluno {} ({}) - semestre {}/{} - {} disciplina(s), {} credito(s) a cobrar.",
                aluno.getNome(),
                aluno.getNumeroMatricula(),
                semestre != null ? semestre.getAno() : "?",
                semestre != null ? semestre.getPeriodo() : "?",
                matriculas.size(),
                totalCreditos);
    }
}
