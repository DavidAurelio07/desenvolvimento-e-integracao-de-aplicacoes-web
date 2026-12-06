package com.example.sistema_matriculas.controller;

import com.example.sistema_matriculas.dto.CursoRequest;
import com.example.sistema_matriculas.dto.DisciplinaRequest;
import com.example.sistema_matriculas.dto.DisciplinaResponse;
import com.example.sistema_matriculas.dto.PeriodoRequest;
import com.example.sistema_matriculas.dto.SemestreRequest;
import com.example.sistema_matriculas.dto.UsuarioRequest;
import com.example.sistema_matriculas.dto.UsuarioResponse;
import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.StatusDisciplina;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.model.enums.StatusMatricula;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.CursoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.MatriculaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import com.example.sistema_matriculas.repository.ProfessorRepository;
import com.example.sistema_matriculas.repository.SemestreRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import com.example.sistema_matriculas.dto.CurriculoRequest;
import com.example.sistema_matriculas.dto.CurriculoResponse;
import com.example.sistema_matriculas.service.CurriculoService;
import com.example.sistema_matriculas.service.MatriculaService;
import com.example.sistema_matriculas.service.RegraNegocioException;
import com.example.sistema_matriculas.service.UsuarioService;
import com.example.sistema_matriculas.dto.UsuarioUpdateRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administracao feita pela secretaria: cursos, disciplinas, semestres,
 * periodos de matricula e encerramento do periodo (RN06).
 */
@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoMatriculaRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final CurriculoRepository curriculoRepository;
    private final MatriculaService matriculaService;
    private final CurriculoService curriculoService;
    private final UsuarioService usuarioService;

    public SecretariaController(
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            ProfessorRepository professorRepository,
            UsuarioRepository usuarioRepository,
            MatriculaRepository matriculaRepository,
            CurriculoRepository curriculoRepository,
            MatriculaService matriculaService,
            CurriculoService curriculoService,
            UsuarioService usuarioService) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.semestreRepository = semestreRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.curriculoRepository = curriculoRepository;
        this.matriculaService = matriculaService;
        this.curriculoService = curriculoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Semestre de referencia para contagens: o do periodo aberto; se nao houver,
     * o do periodo mais recente cadastrado.
     */
    private Semestre semestreReferencia() {
        List<PeriodoMatricula> periodos = periodoMatriculaRepository.findAll();
        return periodos.stream()
                .filter(PeriodoMatricula::estaAberto)
                .map(PeriodoMatricula::getSemestre)
                .findFirst()
                .orElseGet(() -> periodos.isEmpty()
                        ? null
                        : periodos.get(periodos.size() - 1).getSemestre());
    }

    private DisciplinaResponse disciplinaComInscritos(Disciplina d, Semestre semestre) {
        if (semestre == null) {
            return DisciplinaResponse.de(d, 0);
        }
        long ativas = matriculaRepository
                .countByDisciplinaAndSemestreAndStatus(d, semestre, StatusMatricula.ATIVA);
        return DisciplinaResponse.de(d, (int) ativas);
    }

    // ===== Usuarios =====

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::de)
                .toList();
    }

    @GetMapping("/professores")
    public List<UsuarioResponse> listarProfessores() {
        // A colecao "usuarios" guarda os tres perfis; filtra apenas Professores reais.
        return usuarioRepository.findAll().stream()
                .filter(u -> u instanceof Professor)
                .map(UsuarioResponse::de)
                .toList();
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> cadastrarUsuario(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.cadastrar(req)));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> atualizarUsuario(
            @PathVariable String id, @Valid @RequestBody UsuarioUpdateRequest req) {
        return ResponseEntity.ok(UsuarioResponse.de(usuarioService.atualizar(id, req)));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> excluirUsuario(@PathVariable String id, Principal principal) {
        usuarioService.excluir(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // ===== Curriculos =====

    @GetMapping("/curriculos")
    public List<CurriculoResponse> listarCurriculos() {
        return curriculoRepository.findAll().stream()
                .map(CurriculoResponse::de)
                .toList();
    }

    @PostMapping("/curriculos")
    public ResponseEntity<CurriculoResponse> gerarCurriculo(@Valid @RequestBody CurriculoRequest req) {
        Semestre semestre = semestreRepository.findById(req.semestreId())
                .orElseThrow(() -> new RegraNegocioException("Semestre nao encontrado."));

        List<Disciplina> disciplinas = new java.util.ArrayList<>();
        if (req.disciplinaIds() != null) {
            for (String id : req.disciplinaIds()) {
                Disciplina d = disciplinaRepository.findById(id)
                        .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada: " + id));
                disciplinas.add(d);
            }
        }

        return ResponseEntity.ok(CurriculoResponse.de(curriculoService.gerarCurriculo(semestre, disciplinas)));
    }

    // ===== Cursos =====

    @GetMapping("/cursos")
    public List<Curso> listarCursos() {
        return cursoRepository.findAll();
    }

    @PostMapping("/cursos")
    public ResponseEntity<Curso> criarCurso(@Valid @RequestBody CursoRequest req) {
        Curso curso = new Curso();
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return ResponseEntity.ok(cursoRepository.save(curso));
    }

    @PutMapping("/cursos/{id}")
    public ResponseEntity<Curso> atualizarCurso(@PathVariable String id, @Valid @RequestBody CursoRequest req) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Curso nao encontrado."));
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return ResponseEntity.ok(cursoRepository.save(curso));
    }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<Void> excluirCurso(@PathVariable String id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Curso nao encontrado."));
        if (disciplinaRepository.existsByCurso(curso)) {
            throw new RegraNegocioException("Curso possui disciplinas vinculadas.");
        }
        cursoRepository.delete(curso);
        return ResponseEntity.noContent().build();
    }

    // ===== Disciplinas =====

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> listarDisciplinas() {
        Semestre semestre = semestreReferencia();
        return disciplinaRepository.findAll().stream()
                .map(d -> disciplinaComInscritos(d, semestre))
                .toList();
    }

    @PostMapping("/disciplinas")
    public ResponseEntity<DisciplinaResponse> criarDisciplina(@Valid @RequestBody DisciplinaRequest req) {
        Disciplina disciplina = new Disciplina();
        preencherDisciplina(disciplina, req);
        return ResponseEntity.ok(DisciplinaResponse.de(disciplinaRepository.save(disciplina)));
    }

    @PutMapping("/disciplinas/{id}")
    public ResponseEntity<DisciplinaResponse> atualizarDisciplina(
            @PathVariable String id, @Valid @RequestBody DisciplinaRequest req) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));
        preencherDisciplina(disciplina, req);
        return ResponseEntity.ok(DisciplinaResponse.de(disciplinaRepository.save(disciplina)));
    }

    @DeleteMapping("/disciplinas/{id}")
    public ResponseEntity<Void> excluirDisciplina(@PathVariable String id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));
        if (matriculaRepository.existsByDisciplina(disciplina)) {
            throw new RegraNegocioException("Disciplina possui matriculas vinculadas.");
        }
        if (curriculoRepository.existsByDisciplinasContaining(disciplina)) {
            throw new RegraNegocioException("Disciplina esta em um curriculo; remova-a do curriculo primeiro.");
        }
        disciplinaRepository.delete(disciplina);
        return ResponseEntity.noContent().build();
    }

    private void preencherDisciplina(Disciplina disciplina, DisciplinaRequest req) {
        disciplina.setNome(req.nome());
        disciplina.setCreditos(req.creditos());
        disciplina.setTipo(parseTipo(req.tipo()));

        if (req.cursoId() != null && !req.cursoId().isBlank()) {
            Curso curso = cursoRepository.findById(req.cursoId())
                    .orElseThrow(() -> new RegraNegocioException("Curso nao encontrado."));
            disciplina.setCurso(curso);
        } else {
            disciplina.setCurso(null);
        }
        if (req.professorId() != null && !req.professorId().isBlank()) {
            Professor professor = professorRepository.findById(req.professorId())
                    .orElseThrow(() -> new RegraNegocioException("Professor nao encontrado."));
            disciplina.setProfessor(professor);
        } else {
            disciplina.setProfessor(null);
        }
    }

    /**
     * Reabre uma disciplina cancelada, voltando o status para ABERTA. Util
     * para corrigir disciplinas que foram canceladas ao encerrar um periodo.
     */
    @PostMapping("/disciplinas/{id}/reabrir")
    public ResponseEntity<DisciplinaResponse> reabrirDisciplina(@PathVariable String id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Disciplina nao encontrada."));
        disciplina.setStatus(StatusDisciplina.ABERTA);
        return ResponseEntity.ok(DisciplinaResponse.de(disciplinaRepository.save(disciplina)));
    }

    // ===== Semestres =====

    @GetMapping("/semestres")
    public List<Semestre> listarSemestres() {
        return semestreRepository.findAll();
    }

    @PostMapping("/semestres")
    public ResponseEntity<Semestre> criarSemestre(@Valid @RequestBody SemestreRequest req) {
        Semestre semestre = new Semestre();
        semestre.setAno(req.ano());
        semestre.setPeriodo(req.periodo());
        return ResponseEntity.ok(semestreRepository.save(semestre));
    }

    @PutMapping("/semestres/{id}")
    public ResponseEntity<Semestre> atualizarSemestre(@PathVariable String id, @Valid @RequestBody SemestreRequest req) {
        Semestre semestre = semestreRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Semestre nao encontrado."));
        semestre.setAno(req.ano());
        semestre.setPeriodo(req.periodo());
        return ResponseEntity.ok(semestreRepository.save(semestre));
    }

    @DeleteMapping("/semestres/{id}")
    public ResponseEntity<Void> excluirSemestre(@PathVariable String id) {
        Semestre semestre = semestreRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Semestre nao encontrado."));
        if (periodoMatriculaRepository.existsBySemestre(semestre)) {
            throw new RegraNegocioException("Semestre possui periodo de matriculas vinculado.");
        }
        if (curriculoRepository.existsBySemestre(semestre)) {
            throw new RegraNegocioException("Semestre possui curriculo vinculado.");
        }
        semestreRepository.delete(semestre);
        return ResponseEntity.noContent().build();
    }

    // ===== Periodos de matricula =====

    @GetMapping("/periodos")
    public List<PeriodoMatricula> listarPeriodos() {
        return periodoMatriculaRepository.findAll();
    }

    @PostMapping("/periodos")
    public ResponseEntity<PeriodoMatricula> abrirPeriodo(@Valid @RequestBody PeriodoRequest req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new RegraNegocioException("A data de fim nao pode ser anterior a data de inicio.");
        }
        Semestre semestre = semestreRepository.findById(req.semestreId())
                .orElseThrow(() -> new RegraNegocioException("Semestre nao encontrado."));

        PeriodoMatricula periodo = periodoMatriculaRepository.findBySemestre(semestre)
                .orElseGet(PeriodoMatricula::new);
        if (periodo.isEncerrado()) {
            throw new RegraNegocioException("O periodo deste semestre ja foi encerrado e nao pode ser redefinido.");
        }
        periodo.setSemestre(semestre);
        periodo.setDataInicio(req.dataInicio());
        periodo.setDataFim(req.dataFim());
        return ResponseEntity.ok(periodoMatriculaRepository.save(periodo));
    }

    @PostMapping("/periodos/{id}/encerrar")
    public ResponseEntity<MatriculaService.ResultadoEncerramento> encerrarPeriodo(@PathVariable String id) {
        PeriodoMatricula periodo = periodoMatriculaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Periodo nao encontrado."));
        MatriculaService.ResultadoEncerramento resultado = matriculaService.processarFimDoPeriodo(periodo);
        return ResponseEntity.ok(resultado);
    }

    private TipoDisciplina parseTipo(String tipo) {
        try {
            return TipoDisciplina.valueOf(tipo.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Tipo invalido. Use OBRIGATORIA ou OPTATIVA.");
        }
    }
}
