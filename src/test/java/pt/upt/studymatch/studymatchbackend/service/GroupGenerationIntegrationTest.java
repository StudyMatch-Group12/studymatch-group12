package pt.upt.studymatch.studymatchbackend.service;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import pt.upt.studymatch.studymatchbackend.model.*;
import pt.upt.studymatch.studymatchbackend.repository.*;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:groups;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@Transactional
class GroupGenerationIntegrationTest {
    @Autowired EstudanteRepository students;
    @Autowired GroupingContextRepository contexts;
    @Autowired GroupGenerationRepository generations;
    @Autowired GroupAssignmentRepository assignments;
    @Autowired GroupGenerationService service;
    @Autowired WebApplicationContext webContext;

    @Test
    void exportsOnlyTheRequestedGeneration() throws Exception {
        Estudante firstStudent = students.save(new Estudante(
            "João", "csv1@upt.pt", "pass", "001", "EI"
        ));
        Estudante secondStudent = students.save(new Estudante(
            "Inês", "csv2@upt.pt", "pass", "002", "EI"
        ));
        GroupingContext context = contexts.save(new GroupingContext(
            "Projeto, Ciência", Set.of(firstStudent, secondStudent)
        ));
        GroupGeneration first = generations.save(new GroupGeneration(context));
        GroupGeneration second = generations.save(new GroupGeneration(context));
        assignments.saveAllAndFlush(List.of(
            new GroupAssignment(first, firstStudent, 1),
            new GroupAssignment(second, secondStudent, 2)
        ));

        var mvc = MockMvcBuilders.webAppContextSetup(webContext).build();
        String path = "/api/group-generations/{generationId}/csv";
        String csvHeader = "\uFEFFatividade,grupo,numero_estudante,nome\r\n";
        mvc.perform(get(path, first.getId()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=groups-" + first.getId() + ".csv"))
            .andExpect(content().contentType("text/csv;charset=UTF-8"))
            .andExpect(content().bytes((csvHeader + "\"Projeto, Ciência\",1,\"001\",\"João\"\r\n")
                .getBytes(UTF_8)));
        mvc.perform(get(path, second.getId()))
            .andExpect(status().isOk())
            .andExpect(content().bytes((csvHeader + "\"Projeto, Ciência\",2,\"002\",\"Inês\"\r\n")
                .getBytes(UTF_8)));
    }

    @Test
    void returns404ForMissingCsvGeneration() throws Exception {
        MockMvcBuilders.webAppContextSetup(webContext).build()
            .perform(get("/api/group-generations/{generationId}/csv", Long.MAX_VALUE))
            .andExpect(status().isNotFound())
            .andExpect(header().doesNotExist(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void generatesPersistsAndRetrievesGroups() {
        Set<Estudante> eligible = new LinkedHashSet<>();
        for (int i = 1; i <= 8; i++) {
            eligible.add(students.save(new Estudante(
                "Aluno " + i,
                "aluno" + i + "@upt.pt",
                "pass",
                "G" + i,
                "EI"
            )));
        }

        GroupingContext context = contexts.save(
            new GroupingContext("Projeto QS", eligible)
        );

        var first = service.generate(context.getId());
        assertEquals(2, first.groups().size());
        assertEquals(8, first.groups().stream()
            .mapToInt(group -> group.members().size())
            .sum());

        var retrieved = service.get(first.id());
        assertEquals(first.id(), retrieved.id());
        assertEquals(2, retrieved.groups().size());

        var second = service.generate(context.getId());
        assertNotEquals(first.id(), second.id());
        assertEquals(2, service.list(context.getId()).size());
    }

    @Test
    void invalidConfigurationDoesNotCreateGeneration() {
        Set<Estudante> eligible = new LinkedHashSet<>();
        for (int i = 1; i <= 6; i++) {
            eligible.add(students.save(new Estudante(
                "Inválido " + i,
                "invalido" + i + "@upt.pt",
                "pass",
                "X" + i,
                "EI"
            )));
        }

        GroupingContext context = contexts.save(
            new GroupingContext("Impossível", eligible)
        );

        assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> service.generate(context.getId())
        );
        assertTrue(service.list(context.getId()).isEmpty());
    }
}
