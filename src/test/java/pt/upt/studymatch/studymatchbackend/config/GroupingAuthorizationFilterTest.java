package pt.upt.studymatch.studymatchbackend.config;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;
import static org.junit.jupiter.api.Assertions.*;

class GroupingAuthorizationFilterTest {
    private final GroupingAuthorizationFilter filter = new GroupingAuthorizationFilter("admin", PasswordHash.create("segredo"));

    @Test void rejectsMissingMalformedAndWrongCredentials() throws Exception {
        for (String header : new String[]{null, "Basic ***", basic("admin", "errada"), basic("outro", "segredo")}) {
            var request = new MockHttpServletRequest("POST", "/api/grouping-contexts");
            if (header != null) request.addHeader("Authorization", header);
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertEquals(401, response.getStatus());
        }
    }

    @Test void permitsAuthorizedPostsAndPublicReads() throws Exception {
        for (String path : new String[]{"/api/grouping-contexts", "/api/grouping-contexts/12/generations"}) {
            var request = new MockHttpServletRequest("POST", path);
            request.addHeader("Authorization", basic("admin", "segredo"));
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertEquals(200, response.getStatus());
        }
        var request = new MockHttpServletRequest("GET", "/api/grouping-contexts");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        assertEquals(200, response.getStatus());
    }

    @Test void missingServerConfigurationFailsClosed() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/grouping-contexts");
        request.addHeader("Authorization", basic("admin", "segredo"));
        var response = new MockHttpServletResponse();
        new GroupingAuthorizationFilter("", "").doFilter(request, response, new MockFilterChain());
        assertEquals(401, response.getStatus());
    }

    @Test void rejectsMatrixAndEncodedPathVariants() throws Exception {
        for (String path : new String[]{
            "/api/grouping-contexts;probe=1",
            "/api/grouping-contexts/12/generations;probe=1",
            "/api;probe=1/grouping-contexts",
            "/api/grouping%2Dcontexts"
        }) {
            var request = new MockHttpServletRequest("POST", path);
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertEquals(401, response.getStatus(), path);
        }
    }

    private String basic(String user, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
