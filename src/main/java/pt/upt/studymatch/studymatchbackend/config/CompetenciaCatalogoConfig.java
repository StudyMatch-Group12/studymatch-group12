package pt.upt.studymatch.studymatchbackend.config;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;
import pt.upt.studymatch.studymatchbackend.model.Competencia;
import pt.upt.studymatch.studymatchbackend.model.CompetenciaPeso;
import pt.upt.studymatch.studymatchbackend.model.CourseUnit;
import pt.upt.studymatch.studymatchbackend.repository.CompetenciaPesoRepository;
import pt.upt.studymatch.studymatchbackend.repository.CompetenciaRepository;
import pt.upt.studymatch.studymatchbackend.repository.CourseUnitRepository;

@Configuration
public class CompetenciaCatalogoConfig {
    @Bean
    CommandLineRunner inicializarCompetencias(CompetenciaRepository repository) {
        return args -> garantirCompetencias(repository);
    }

    private static void garantirCompetencias(CompetenciaRepository repository) {
        if (repository.count() == 0) {
            repository.save(new Competencia("Programação", "Desenvolvimento de software"));
            repository.save(new Competencia("Comunicação", "Partilha clara de ideias"));
            repository.save(new Competencia("Trabalho em equipa", "Colaboração em grupo"));
        }
    }

    private record UnidadeInicial(String codigo, String nome, int ano, int semestre, int ects,
                                  Map<String, Double> pesos) {}

    // O peso só é comparável entre UCs da mesma competência (média ponderada das notas).
    private static final List<UnidadeInicial> UNIDADES_INICIAIS = List.of(
        new UnidadeInicial("EI-FP", "Fundamentos de Programação", 1, 1, 6,
            Map.of("Programação", 90.0)),
        new UnidadeInicial("EI-MD", "Matemática Discreta", 1, 1, 6,
            Map.of("Programação", 30.0)),
        new UnidadeInicial("EI-POO", "Programação Orientada a Objetos", 1, 2, 6,
            Map.of("Programação", 90.0, "Trabalho em equipa", 30.0)),
        new UnidadeInicial("EI-AED", "Algoritmos e Estruturas de Dados", 2, 1, 6,
            Map.of("Programação", 100.0)),
        new UnidadeInicial("EI-BD", "Bases de Dados", 2, 1, 6,
            Map.of("Programação", 60.0)),
        new UnidadeInicial("EI-RC", "Redes de Computadores", 2, 2, 6,
            Map.of("Programação", 40.0, "Trabalho em equipa", 30.0)),
        new UnidadeInicial("EI-ES", "Engenharia de Software", 2, 2, 6,
            Map.of("Programação", 60.0, "Trabalho em equipa", 80.0, "Comunicação", 50.0)),
        new UnidadeInicial("EI-IPM", "Interação Pessoa-Máquina", 3, 1, 6,
            Map.of("Comunicação", 70.0, "Trabalho em equipa", 40.0)),
        new UnidadeInicial("EI-QS", "Qualidade de Software", 3, 1, 6,
            Map.of("Programação", 50.0, "Trabalho em equipa", 40.0)),
        new UnidadeInicial("EI-IA", "Inteligência Artificial", 3, 2, 6,
            Map.of("Programação", 70.0)),
        new UnidadeInicial("EI-PEI", "Projeto de Engenharia Informática", 3, 2, 12,
            Map.of("Programação", 70.0, "Comunicação", 80.0, "Trabalho em equipa", 100.0)));

    /**
     * Carrega UCs e pesos numa instalação limpa. Uma UC cujo código já existe fica como está,
     * com os seus pesos; cada UC nova é gravada com os pesos numa só transação.
     */
    @Bean
    CommandLineRunner inicializarUnidadesCurriculares(
            CourseUnitRepository unidades, CompetenciaRepository competencias,
            CompetenciaPesoRepository pesos, TransactionTemplate transacao) {
        return args -> {
            garantirCompetencias(competencias); // a ordem entre os dois runners não é garantida
            Map<String, Competencia> porNome = competencias.findAll().stream()
                .collect(Collectors.toMap(Competencia::getNome, Function.identity(), (a, b) -> a));
            for (UnidadeInicial inicial : UNIDADES_INICIAIS) {
                if (unidades.findByCode(inicial.codigo()).isPresent()) continue;
                transacao.executeWithoutResult(estado -> {
                    CourseUnit unidade = unidades.save(new CourseUnit(
                        inicial.codigo(), inicial.nome(), inicial.ano(), inicial.semestre(), inicial.ects()));
                    inicial.pesos().forEach((nome, peso) ->
                        pesos.save(new CompetenciaPeso(unidade, porNome.get(nome), peso)));
                });
            }
        };
    }
}
