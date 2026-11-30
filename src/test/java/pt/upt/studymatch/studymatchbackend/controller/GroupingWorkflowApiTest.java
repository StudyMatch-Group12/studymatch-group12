package pt.upt.studymatch.studymatchbackend.controller;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pt.upt.studymatch.studymatchbackend.model.Estudante;
import pt.upt.studymatch.studymatchbackend.model.GroupAssignment;
import pt.upt.studymatch.studymatchbackend.model.GroupGeneration;
import pt.upt.studymatch.studymatchbackend.model.GroupingContext;
import pt.upt.studymatch.studymatchbackend.repository.EstudanteRepository;
import pt.upt.studymatch.studymatchbackend.repository.GroupAssignmentRepository;
import pt.upt.studymatch.studymatchbackend.repository.GroupGenerationRepository;
import pt.upt.studymatch.studymatchbackend.repository.GroupingContextRepository;
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:grouping-api;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class GroupingWorkflowApiTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @DynamicPropertySource
    static void authorization(DynamicPropertyRegistry properties) {
        properties.add("group.admin.username", () -> "docente");
        properties.add("group.admin.password-hash", () -> PasswordHash.create("segredo123"));
    }

    @Autowired MockMvc mvc;
    @Autowired EstudanteRepository students;
    @Autowired EntityManager entityManager;
    @Autowired GroupingContextRepository contexts;
    @Autowired GroupGenerationRepository generations;
    @Autowired GroupAssignmentRepository assignments;

    @Test
    void fullWorkflowChecksAuthorizationValidationPersistenceAndCsv() throws Exception {
        long[] ids = new long[4];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = students.save(new Estudante("Aluno " + i,
                "fase2api" + i + "@upt.pt", "segredo123", "API" + i, "EI")).getId();
        }
        String body = "{\"name\":\"Projeto CSV\",\"studentIds\":[" +
            ids[0] + "," + ids[1] + "," + ids[2] + "," + ids[3] + "]}";

        mvc.perform(post("/api/grouping-contexts").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/grouping-contexts;probe=1").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/grouping-contexts").header("Authorization", basic("docente", "errada"))
            .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/grouping-contexts").header("Authorization", basic("docente", "segredo123"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Inválido\",\"studentIds\":[" + ids[0] + "," + ids[0] + "]}"))
            .andExpect(status().isBadRequest());

        var contextResult = mvc.perform(post("/api/grouping-contexts")
            .header("Authorization", basic("docente", "segredo123"))
            .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.studentIds.length()").value(4))
            .andReturn();
        long contextId = JSON.readTree(contextResult.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/grouping-contexts/{id}", contextId)).andExpect(status().isOk());
        mvc.perform(post("/api/grouping-contexts/{id}/generations", contextId))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/grouping-contexts/{id}/generations;probe=1", contextId))
            .andExpect(status().isUnauthorized());

        var generationResult = mvc.perform(post("/api/grouping-contexts/{id}/generations", contextId)
            .header("Authorization", basic("docente", "segredo123")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.groups[0].members.length()").value(4))
            .andExpect(jsonPath("$.groups[0].meanScore").value(3.0))
            .andReturn();
        long generationId = JSON.readTree(generationResult.getResponse().getContentAsString()).get("id").asLong();
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get("/api/group-generations/{id}", generationId))
            .andExpect(status().isOk()).andExpect(jsonPath("$.groups[0].members.length()").value(4));
        mvc.perform(get("/api/grouping-contexts/{id}/generations", contextId))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(generationId));

        byte[] csv = mvc.perform(get("/api/group-generations/{id}/csv", generationId))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", "attachment; filename=groups-" + generationId + ".csv"))
            .andReturn().getResponse().getContentAsByteArray();
        String text = new String(csv, StandardCharsets.UTF_8);
        assertTrue(text.startsWith("\uFEFFatividade,grupo,numero_estudante,nome\r\n"));
        assertEquals(5, text.lines().count());
        assertTrue(text.contains("\"Projeto CSV\""));
        mvc.perform(get("/api/group-generations/999999999/csv")).andExpect(status().isNotFound());
    }

    @Test
    void oldGenerationsExplicitlyHaveNoIndicators() throws Exception {
        java.util.Set<Estudante> participants = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 4; i++) {
            participants.add(students.save(new Estudante("Antigo " + i,
                "antigo" + i + "@upt.pt", "segredo123", "OLD" + i, "EI")));
        }
        var context = contexts.save(new GroupingContext("Histórico", participants));
        var generation = generations.save(new GroupGeneration(context));
        for (Estudante student : participants) {
            assignments.save(new GroupAssignment(generation, student, 1));
        }
        entityManager.flush();
        entityManager.clear();

        var result = mvc.perform(get("/api/group-generations/{id}", generation.getId()))
            .andExpect(status().isOk()).andReturn();
        var group = JSON.readTree(result.getResponse().getContentAsString()).get("groups").get(0);
        assertTrue(group.get("meanScore").isNull());
        assertTrue(group.get("scoreSpread").isNull());
    }

    private static String basic(String user, String password) {
        return "Basic " + Base64.getEncoder().encodeToString(
            (user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
