package pt.upt.studymatch.studymatchbackend.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class ApiSecurityHeadersFilterTest {
    @Test
    void headersArePresentBeforeAuthorizationCanRejectTheRequest() throws Exception {
        var response = new MockHttpServletResponse();
        var request = new MockHttpServletRequest("POST", "/api/grouping-contexts");
        new ApiSecurityHeadersFilter().doFilter(request, response,
            (req, res) -> new GroupingAuthorizationFilter("", "").doFilter(req, res, new MockFilterChain()));
        assertEquals(401, response.getStatus());
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("no-store", response.getHeader("Cache-Control"));
    }
}
