package pt.upt.studymatch.studymatchbackend.config;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {
    @Test
    void configuredProductionOriginReplacesLocalOrigins() throws Exception {
        var filter = new CorsConfig().corsFilter(List.of("https://studymatch.example")).getFilter();
        var request = new MockHttpServletRequest("GET", "/api/competencias");
        request.setServletPath("/api/competencias");
        request.addHeader(HttpHeaders.ORIGIN, "https://studymatch.example");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals("https://studymatch.example", response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertNotNull(chain.getRequest());

        request = new MockHttpServletRequest("GET", "/api/competencias");
        request.setServletPath("/api/competencias");
        request.addHeader(HttpHeaders.ORIGIN, "http://localhost:3000");
        response = new MockHttpServletResponse();
        chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        assertNull(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertNull(chain.getRequest());
    }

    @Test
    void rejectsWildcardConfigurationAtStartup() {
        var configuration = new CorsConfig();
        var origins = List.of("*");
        assertThrows(IllegalArgumentException.class, () -> configuration.corsFilter(origins));
    }
}
