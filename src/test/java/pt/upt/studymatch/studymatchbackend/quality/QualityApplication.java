package pt.upt.studymatch.studymatchbackend.quality;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import pt.upt.studymatch.studymatchbackend.StudymatchBackendApplication;
import pt.upt.studymatch.studymatchbackend.model.Estudante;
import pt.upt.studymatch.studymatchbackend.model.GroupingContext;
import pt.upt.studymatch.studymatchbackend.repository.EstudanteRepository;
import pt.upt.studymatch.studymatchbackend.repository.GroupingContextRepository;
import pt.upt.studymatch.studymatchbackend.service.GroupGenerationService;

/** Local, disposable fixture. Test classpath only; never included in the release jar. */
@TestConfiguration(proxyBeanMethods = false)
public class QualityApplication {
    public static void main(String[] args) {
        SpringApplication.from(StudymatchBackendApplication::main)
            .with(QualityApplication.class).run(args);
    }

    @Bean
    CommandLineRunner qualityFixture(EstudanteRepository students,
            GroupingContextRepository contexts, GroupGenerationService generations) {
        return args -> {
            var participants = new LinkedHashSet<Estudante>();
            for (int i = 1; i <= 100; i++) {
                participants.add(students.save(new Estudante("Aluno Qualidade " + i,
                    "quality" + i + "@upt.pt", "unused-test-fixture", "Q" + i, "EI")));
            }
            var context = contexts.save(new GroupingContext("Qualidade — 100 alunos", participants));
            var generation = generations.generate(context.getId());
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target/quality-fixture.json"),
                "{\"contextId\":" + context.getId() + ",\"generationId\":" + generation.id()
                    + ",\"students\":100,\"groups\":20}");
        };
    }
}
