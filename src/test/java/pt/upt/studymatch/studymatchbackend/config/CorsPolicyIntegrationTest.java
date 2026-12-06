package pt.upt.studymatch.studymatchbackend.config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pt.upt.studymatch.studymatchbackend.model.Estudante;
import pt.upt.studymatch.studymatchbackend.repository.EstudanteRepository;
import pt.upt.studymatch.studymatchbackend.repository.GroupingContextRepository;
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;
import tools.jackson.databind.json.JsonMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:cors-policy;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class CorsPolicyIntegrationTest {
    private static final String TRUSTED_ORIGIN = "http://localhost:3000";
    private static final String ADMIN_PASSWORD = "cors-test-password";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @DynamicPropertySource
    static void authorization(DynamicPropertyRegistry properties) {
        properties.add("group.admin.username", () -> "cors-admin");
        properties.add("group.admin.password-hash", () -> PasswordHash.create(ADMIN_PASSWORD));
    }

    @Autowired MockMvc mvc;
    @Autowired EstudanteRepository students;
    @Autowired GroupingContextRepository contexts;

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:3000", "http://localhost:5173"})
    void allowsTrustedOriginsAcrossApiControllers(String origin) throws Exception {
        for (String path : List.of("/api/course-units", "/api/estudantes", "/api/competencias", "/api/grouping-contexts")) {
            mvc.perform(get(path).header(HttpHeaders.ORIGIN, origin))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://untrusted.invalid", "null", "http://localhost:3000.untrusted.invalid",
        "https://localhost:3000", "http://localhost:3001"
    })
    void rejectsUntrustedOriginsAcrossApiControllers(String origin) throws Exception {
        for (String path : List.of("/api/course-units", "/api/estudantes", "/api/competencias", "/api/grouping-contexts")) {
            mvc.perform(get(path).header(HttpHeaders.ORIGIN, origin))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/grouping-contexts", "/api/grouping-contexts/1/generations"})
    void allowsUnauthenticatedPreflightForProtectedPosts(String path) throws Exception {
        mvc.perform(options(path).header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, TRUSTED_ORIGIN))
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("POST")))
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, not(containsString("DELETE"))))
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsString("authorization")))
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsString("content-type")));
        assertEquals(0L, contexts.count());
    }

    @Test
    void rejectsPreflightFromUntrustedOrigin() throws Exception {
        mvc.perform(options("/api/grouping-contexts").header(HttpHeaders.ORIGIN, "https://untrusted.invalid")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void rejectsUnnecessaryMethodsAndHeaders() throws Exception {
        mvc.perform(options("/api/grouping-contexts").header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        mvc.perform(options("/api/grouping-contexts").header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "x-untrusted-header"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void unauthorizedPostsStillReturnCorsHeadersToTrustedOrigin() throws Exception {
        mvc.perform(post("/api/grouping-contexts").header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, TRUSTED_ORIGIN))
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"StudyMatch groups\""));
        assertEquals(0L, contexts.count());
    }

    @Test
    void authorizedCrossOriginWorkflowCreatesContextGeneratesGroupsAndExportsCsv() throws Exception {
        List<Long> ids = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            ids.add(students.save(new Estudante("Aluno " + i, "cors" + i + "@upt.pt",
                "unused-test-password", "CORS" + i, "EI")).getId());
        }
        String contextBody = JSON.writeValueAsString(java.util.Map.of("name", "CORS project", "studentIds", ids));
        var context = mvc.perform(post("/api/grouping-contexts").header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN)
                .header(HttpHeaders.AUTHORIZATION, basic()).contentType(MediaType.APPLICATION_JSON).content(contextBody))
            .andExpect(status().isCreated())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, TRUSTED_ORIGIN)).andReturn();
        long contextId = JSON.readTree(context.getResponse().getContentAsString()).get("id").asLong();
        var generation = mvc.perform(post("/api/grouping-contexts/{id}/generations", contextId)
                .header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN).header(HttpHeaders.AUTHORIZATION, basic()))
            .andExpect(status().isCreated())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, TRUSTED_ORIGIN))
            .andExpect(jsonPath("$.groups[0].members.length()").value(4)).andReturn();
        long generationId = JSON.readTree(generation.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/group-generations/{id}/csv", generationId).header(HttpHeaders.ORIGIN, TRUSTED_ORIGIN))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, TRUSTED_ORIGIN))
            .andExpect(content().contentType("text/csv;charset=UTF-8"));
    }

    @Test
    void untrustedOriginCannotReachProtectedWriteEvenWithValidCredentials() throws Exception {
        mvc.perform(post("/api/grouping-contexts").header(HttpHeaders.ORIGIN, "https://untrusted.invalid")
                .header(HttpHeaders.AUTHORIZATION, basic()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertEquals(0L, contexts.count());
    }

    @Test
    void sameOriginAndRequestsWithoutOriginRemainAvailable() throws Exception {
        mvc.perform(get("/api/course-units"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        mvc.perform(get("/api/course-units").header(HttpHeaders.ORIGIN, "http://localhost"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private String basic() {
        return "Basic " + Base64.getEncoder().encodeToString(
            ("cors-admin:" + ADMIN_PASSWORD).getBytes(StandardCharsets.UTF_8));
    }
}
