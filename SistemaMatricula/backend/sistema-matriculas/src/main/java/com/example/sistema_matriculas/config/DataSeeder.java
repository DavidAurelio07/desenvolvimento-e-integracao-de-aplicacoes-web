package com.example.sistema_matriculas.config;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Curso;
import com.example.sistema_matriculas.model.Disciplina;
import com.example.sistema_matriculas.model.PeriodoMatricula;
import com.example.sistema_matriculas.model.Professor;
import com.example.sistema_matriculas.model.Secretaria;
import com.example.sistema_matriculas.model.Semestre;
import com.example.sistema_matriculas.model.enums.TipoDisciplina;
import com.example.sistema_matriculas.repository.CursoRepository;
import com.example.sistema_matriculas.repository.DisciplinaRepository;
import com.example.sistema_matriculas.repository.PeriodoMatriculaRepository;
import com.example.sistema_matriculas.repository.SemestreRepository;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Popula dados de exemplo na primeira execucao, para facilitar a demonstracao:
 * usuarios dos tres perfis, um curso, disciplinas, um semestre e um periodo aberto.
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
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            SemestreRepository semestreRepository,
            PeriodoMatriculaRepository periodoMatriculaRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.semestreRepository = semestreRepository;
        this.periodoMatriculaRepository = periodoMatriculaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByLogin("secretaria").isPresent()) {
            log.info("[SEED] Dados ja existem, nada a inserir.");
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

        // Professor
        Professor professor = new Professor();
        professor.setNome("Prof. Joao Paulo Aramuni");
        professor.setLogin("professor");
        professor.setSenhaHash(passwordEncoder.encode("123456"));
        professor = usuarioRepository.save(professor);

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

        // Disciplinas: 4 obrigatorias + 2 optativas
        criarDisciplina("Algoritmos", 4, TipoDisciplina.OBRIGATORIA, curso, professor);
        criarDisciplina("Estruturas de Dados", 4, TipoDisciplina.OBRIGATORIA, curso, professor);
        criarDisciplina("Banco de Dados", 4, TipoDisciplina.OBRIGATORIA, curso, professor);
        criarDisciplina("Engenharia de Software", 4, TipoDisciplina.OBRIGATORIA, curso, professor);
        criarDisciplina("Jogos Digitais", 2, TipoDisciplina.OPTATIVA, curso, professor);
        criarDisciplina("Computacao Grafica", 2, TipoDisciplina.OPTATIVA, curso, professor);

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

        log.info("[SEED] Concluido. Logins: secretaria / professor / aluno1..aluno3 (senha: 123456).");
    }

    private void criarDisciplina(String nome, int creditos, TipoDisciplina tipo, Curso curso, Professor professor) {
        Disciplina disciplina = new Disciplina();
        disciplina.setNome(nome);
        disciplina.setCreditos(creditos);
        disciplina.setTipo(tipo);
        disciplina.setCurso(curso);
        disciplina.setProfessor(professor);
        disciplinaRepository.save(disciplina);
    }
}
