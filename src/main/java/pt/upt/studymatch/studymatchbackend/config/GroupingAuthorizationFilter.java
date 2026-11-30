package pt.upt.studymatch.studymatchbackend.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;

@Component
public class GroupingAuthorizationFilter extends OncePerRequestFilter {
    private final String username;
    private final String passwordHash;

    public GroupingAuthorizationFilter(
            @Value("${group.admin.username:}") String username,
            @Value("${group.admin.password-hash:}") String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) return true;
        String rawPath = request.getRequestURI().substring(request.getContextPath().length());
        String path;
        try {
            path = UriUtils.decode(rawPath, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException invalidEncoding) {
            path = rawPath;
        }
        // MVC ignores matrix parameters when matching routes; the authorization check must too.
        path = path.replaceAll(";[^/]*", "");
        return !path.startsWith("/api/grouping-contexts");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        boolean valid = false;
        if (header != null && header.startsWith("Basic ") && !username.isBlank() && !passwordHash.isBlank()) {
            try {
                String decoded = new String(Base64.getDecoder().decode(header.substring(6)), StandardCharsets.UTF_8);
                int colon = decoded.indexOf(':');
                if (colon > 0) {
                    valid = MessageDigest.isEqual(decoded.substring(0, colon).getBytes(StandardCharsets.UTF_8),
                        username.getBytes(StandardCharsets.UTF_8))
                        && PasswordHash.matches(decoded.substring(colon + 1), passwordHash);
                }
            } catch (IllegalArgumentException ignored) { /* Invalid Basic value. */ }
        }
        if (!valid) {
            response.setHeader("WWW-Authenticate", "Basic realm=\"StudyMatch groups\"");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Credenciais necessárias");
            return;
        }
        chain.doFilter(request, response);
    }
}
