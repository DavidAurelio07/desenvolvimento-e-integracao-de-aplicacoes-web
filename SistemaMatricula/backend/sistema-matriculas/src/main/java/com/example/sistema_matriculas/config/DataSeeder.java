package com.example.sistema_matriculas.config;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Curriculo;
import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Secretaria;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.repository.CurriculoRepository;
import com.example.sistema_matriculas.repository.CursoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import com.example.sistema_matriculas.repository.SemestreRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Popula dados de exemplo na primeira execucao, para facilitar a demonstracao:
 * usuarios dos tres perfis, dois professores, um curso, disciplinas, um
 * semestre, um periodo aberto e o curriculo do semestre.
 * Desabilite com app.seed.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoMatriculaRepository;
    private final CurriculoRepository curriculoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            CurriculoRepository curriculoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.semestreRepository = semestreRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.curriculoRepository = curriculoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByLogin("secretaria").isPresent()) {
            log.info("[SEED] Dados ja existem; executando apenas a migracao de curriculo.");
            migrarCurriculo();
            return;
        }

        log.info("[SEED] Inserindo dados de exemplo...");

        // Curso
        Curso curso = new Curso();
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        curso = cursoRepository.save(curso);

        // Secretaria
        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Academica");
        secretaria.setLogin("secretaria");
        secretaria.setSenhaHash(passwordEncoder.encode("123456"));
        usuarioRepository.save(secretaria);

        // Dois professores
        Professor professor1 = new Professor();
        professor1.setNome("Prof. Joao Paulo Aramuni");
        professor1.setLogin("professor");
        professor1.setSenhaHash(passwordEncoder.encode("123456"));
        professor1 = usuarioRepository.save(professor1);

        Professor professor2 = new Professor();
        professor2.setNome("Prof. Maria Silva");
        professor2.setLogin("professor2");
        professor2.setSenhaHash(passwordEncoder.encode("123456"));
        professor2 = usuarioRepository.save(professor2);

        // Alunos
        for (int i = 1; i <= 3; i++) {
            Aluno aluno = new Aluno();
            aluno.setNome("Aluno " + i);
            aluno.setLogin("aluno" + i);
            aluno.setSenhaHash(passwordEncoder.encode("123456"));
            aluno.setNumeroMatricula("2024" + String.format("%03d", i));
            aluno.setCurso(curso);
            usuarioRepository.save(aluno);
        }

        // Disciplinas: 4 obrigatorias + 2 optativas, distribuidas entre os dois professores
        List<Disciplina> disciplinas = new ArrayList<>();
        disciplinas.add(criarDisciplina("Algoritmos", 4, TipoDisciplina.OBRIGATORIA, curso, professor1));
        disciplinas.add(criarDisciplina("Estruturas de Dados", 4, TipoDisciplina.OBRIGATORIA, curso, professor1));
        disciplinas.add(criarDisciplina("Banco de Dados", 4, TipoDisciplina.OBRIGATORIA, curso, professor2));
        disciplinas.add(criarDisciplina("Engenharia de Software", 4, TipoDisciplina.OBRIGATORIA, curso, professor2));
        disciplinas.add(criarDisciplina("Jogos Digitais", 2, TipoDisciplina.OPTATIVA, curso, professor1));
        disciplinas.add(criarDisciplina("Computacao Grafica", 2, TipoDisciplina.OPTATIVA, curso, professor2));

        // Semestre e periodo de matricula aberto
        Semestre semestre = new Semestre();
        semestre.setAno(LocalDate.now().getYear());
        semestre.setPeriodo(1);
        semestre = semestreRepository.save(semestre);

        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setSemestre(semestre);
        periodo.setDataInicio(LocalDate.now().minusDays(1));
        periodo.setDataFim(LocalDate.now().plusMonths(1));
        periodoMatriculaRepository.save(periodo);

        // Curriculo do semestre com todas as disciplinas
        Curriculo curriculo = new Curriculo();
        curriculo.setSemestre(semestre);
        curriculo.setDisciplinas(disciplinas);
        curriculoRepository.save(curriculo);

        log.info("[SEED] Concluido. Logins: secretaria / professor / professor2 / aluno1..aluno3 (senha: 123456).");
    }

    /**
     * Migracao idempotente: garante que o semestre do periodo aberto tenha um
     * curriculo. Util para bancos criados antes da feature de curriculo.
     */
    private void migrarCurriculo() {
        periodoMatriculaRepository.findAll().stream()
                .filter(PeriodoMatricula::estaAberto)
                .map(PeriodoMatricula::getSemestre)
                .filter(s -> s != null && curriculoRepository.findBySemestre(s).isEmpty())
                .findFirst()
                .ifPresent(semestre -> {
                    Curriculo curriculo = new Curriculo();
                    curriculo.setSemestre(semestre);
                    curriculo.setDisciplinas(disciplinaRepository.findAll());
                    curriculoRepository.save(curriculo);
                    log.info("[SEED] Curriculo criado para o semestre do periodo aberto (migracao).");
                });
    }

    private Disciplina criarDisciplina(String nome, int creditos, TipoDisciplina tipo, Curso curso, Professor professor) {
        Disciplina disciplina = new Disciplina();
        disciplina.setNome(nome);
        disciplina.setCreditos(creditos);
        disciplina.setTipo(tipo);
        disciplina.setCurso(curso);
        disciplina.setProfessor(professor);
        return disciplinaRepository.save(disciplina);
    }
}
