package pt.upt.studymatch.studymatchbackend.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pt.upt.studymatch.studymatchbackend.model.CourseUnit;
import pt.upt.studymatch.studymatchbackend.model.Enrollment;
import pt.upt.studymatch.studymatchbackend.model.Estudante;
import pt.upt.studymatch.studymatchbackend.repository.CourseUnitRepository;
import pt.upt.studymatch.studymatchbackend.repository.EnrollmentRepository;
import pt.upt.studymatch.studymatchbackend.repository.EstudanteRepository;
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:student-registration;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class StudentRegistrationApiTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String PASSWORD = "registration-test-password";

    @Autowired MockMvc mvc;
    @Autowired EstudanteRepository students;
    @Autowired CourseUnitRepository courseUnits;
    @Autowired EnrollmentRepository enrollments;
    @Autowired EntityManager entityManager;

    @Test
    void registersAndRetrievesStudentWithHashedPassword() throws Exception {
        var request = validRequest();
        request.put("nome", "  Ana  ");
        request.put("email", "  ANA.REGISTRATION@UPT.PT  ");
        request.put("numeroEstudante", "  REG-NEW  ");

        long id = register(request);
        entityManager.flush();
        entityManager.clear();

        Estudante saved = students.findById(id).orElseThrow();
        assertEquals("Ana", saved.getNome());
        assertEquals("ana.registration@upt.pt", saved.getEmail());
        assertEquals("REG-NEW", saved.getNumeroEstudante());
        assertTrue(PasswordHash.matches(PASSWORD, saved.getPassword()));
        assertNotEquals(PASSWORD, saved.getPassword());
        mvc.perform(get("/api/estudantes/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Ana"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void clientIdCannotOverwriteExistingStudentOrRemoveTheirHistory() throws Exception {
        String originalHash = PasswordHash.create("original-password");
        Estudante existing = students.saveAndFlush(new Estudante(
            "Original", "original@upt.pt", originalHash, "REG-ORIGINAL", "Gestão"));
        Long existingId = existing.getId();
        CourseUnit unit = courseUnits.saveAndFlush(new CourseUnit("REG-UC", "Programação", 1, 1, 6));
        Enrollment enrollment = enrollments.saveAndFlush(new Enrollment(existing, unit, "2026/27", 15.0));
        Long enrollmentId = enrollment.getId();
        entityManager.clear();

        var request = validRequest();
        request.put("id", existingId);
        long createdId = register(request);
        entityManager.flush();
        entityManager.clear();

        assertNotEquals(existingId.longValue(), createdId);
        assertEquals(2L, students.count());
        Estudante unchanged = students.findById(existingId).orElseThrow();
        assertEquals("Original", unchanged.getNome());
        assertEquals("original@upt.pt", unchanged.getEmail());
        assertEquals("REG-ORIGINAL", unchanged.getNumeroEstudante());
        assertEquals("Gestão", unchanged.getCurso());
        assertEquals(originalHash, unchanged.getPassword());
        assertEquals(List.of(enrollmentId), unchanged.getEnrollments().stream().map(Enrollment::getId).toList());
        assertEquals(15.0, enrollments.findById(enrollmentId).orElseThrow().getGrade());
    }

    @Test
    void registrationIgnoresClientSuppliedEnrollments() throws Exception {
        CourseUnit unit = courseUnits.saveAndFlush(new CourseUnit("REG-UC", "Programação", 1, 1, 6));
        var request = validRequest();
        request.put("enrollments", List.of(Map.of(
            "courseUnit", Map.of("id", unit.getId()), "academicYear", "2026/27", "grade", 20.0)));

        long id = register(request);
        entityManager.flush();
        entityManager.clear();

        assertEquals(0L, enrollments.count());
        assertTrue(students.findById(id).orElseThrow().getEnrollments().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"nome", "email", "password", "numeroEstudante", "curso"})
    void rejectsMissingRequiredFields(String field) throws Exception {
        var request = validRequest();
        request.remove(field);

        mvc.perform(post("/api/estudantes").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
        assertEquals(0L, students.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "numeroEstudante"})
    void rejectsDuplicateStudentIdentifiers(String field) throws Exception {
        students.saveAndFlush(new Estudante(
            "Original", "original@upt.pt", "unused", "REG-ORIGINAL", "Gestão"));
        var request = validRequest();
        request.put(field, "email".equals(field) ? "original@upt.pt" : "REG-ORIGINAL");

        mvc.perform(post("/api/estudantes").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
        assertEquals(1L, students.count());
    }

    private Map<String, Object> validRequest() {
        return new LinkedHashMap<>(Map.of(
            "nome", "Ana", "email", "ana.registration@upt.pt", "password", PASSWORD,
            "numeroEstudante", "REG-NEW", "curso", "EI"));
    }

    private long register(Map<String, Object> request) throws Exception {
        var result = mvc.perform(post("/api/estudantes").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();
        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains(PASSWORD));
        assertFalse(body.contains("pbkdf2$"));
        return JSON.readTree(body).get("id").asLong();
    }
}
