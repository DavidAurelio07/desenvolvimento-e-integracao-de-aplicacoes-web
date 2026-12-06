package com.example.sistema_matriculas.controller;

import com.example.sistema_matriculas.dto.DisciplinaResponse;
import com.example.sistema_matriculas.dto.MatriculaRequest;
import com.example.sistema_matriculas.dto.MatriculaResponse;
import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.Matricula;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.repository.AlunoRepository;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import com.example.sistema_matriculas.repository.SemestreRepository;
import com.example.sistema_matriculas.service.MatriculaService;
import com.example.sistema_matriculas.service.RegraNegocioException;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operacoes de matricula para o aluno autenticado: listar disciplinas
 * disponiveis, matricular, cancelar e consultar suas matriculas.
 */
@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoMatriculaRepository;
    private final CurriculoRepository curriculoRepository;
    private final AlunoRepository alunoRepository;

    public MatriculaController(
            MatriculaService matriculaService,
            MatriculaRepository matriculaRepository,
            DisciplinaRepository disciplinaRepository,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            CurriculoRepository curriculoRepository,
            AlunoRepository alunoRepository) {
        this.matriculaService = matriculaService;
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.semestreRepository = semestreRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.curriculoRepository = curriculoRepository;
        this.alunoRepository = alunoRepository;
    }

    /**
     * Retorna o semestre cujo periodo de matriculas esta aberto, para o aluno
     * saber em qual semestre realizar as matriculas.
     */
    @GetMapping("/semestre-atual")
    public ResponseEntity<Semestre> semestreAtual() {
        return periodoMatriculaRepository.findAll().stream()
                .filter(PeriodoMatricula::estaAberto)
                .map(PeriodoMatricula::getSemestre)
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Disciplinas disponiveis para matricula: apenas as do curriculo do semestre
     * cujo periodo esta aberto. Lista vazia se nao houver periodo aberto ou curriculo.
     */
    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinasDisponiveis() {
        Semestre semestre = periodoMatriculaRepository.findAll().stream()
                .filter(PeriodoMatricula::estaAberto)
                .map(PeriodoMatricula::getSemestre)
                .findFirst()
                .orElse(null);

        if (semestre == null) {
            return List.of();
        }

        List<Disciplina> doCurriculo = curriculoRepository.findBySemestre(semestre)
                .map(Curriculo::getDisciplinas)
                .orElseGet(List::of);

        return doCurriculo.stream()
                .filter(d -> d.getStatus() != StatusDisciplina.CANCELADA)
                .map(d -> {
                    long ativas = matriculaRepository
                            .countByDisciplinaAndSemestreAndStatus(d, semestre, StatusMatricula.ATIVA);
                    return DisciplinaResponse.de(d, (int) ativas);
                })
                .toList();
    }

    @GetMapping("/minhas")
    public List<MatriculaResponse> minhasMatriculas(Principal principal) {
        Aluno aluno = alunoLogado(principal);
        return matriculaRepository.findByAluno(aluno).stream()
                .map(MatriculaResponse::de)
                .toList();
    }

    @PostMapping
    public ResponseEntity<MatriculaResponse> matricular(
            @Valid @RequestBody MatriculaRequest request, Principal principal) {
        Aluno aluno = alunoLogado(principal);
        Disciplina disciplina = disciplinaRepository.findById(request.disciplinaId())
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));
        Semestre semestre = semestreRepository.findById(request.semestreId())
                .orElseThrow(() -> new RegraNegocioException("Semestre nao encontrado."));

        Matricula matricula = matriculaService.matricular(aluno, disciplina, semestre);
        return ResponseEntity.ok(MatriculaResponse.de(matricula));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable String id, Principal principal) {
        Aluno aluno = alunoLogado(principal);
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Matricula nao encontrada."));

        if (matricula.getAluno() == null || !matricula.getAluno().getId().equals(aluno.getId())) {
            throw new RegraNegocioException("A matricula nao pertence ao aluno autenticado.");
        }

        matriculaService.cancelar(matricula);
        return ResponseEntity.noContent().build();
    }

    private Aluno alunoLogado(Principal principal) {
        return alunoRepository.findByLogin(principal.getName())
                .orElseThrow(() -> new RegraNegocioException("Aluno autenticado nao encontrado."));
    }
}
