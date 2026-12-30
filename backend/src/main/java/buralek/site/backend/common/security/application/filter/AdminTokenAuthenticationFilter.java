package buralek.site.backend.common.security.application.filter;

import buralek.site.backend.common.security.application.properties.AdminTokenProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Authenticates a request as the owner when it carries
 * {@code Authorization: Bearer <token>} with the configured token.
 *
 * <p>The filter never rejects a request itself. A missing or wrong token leaves
 * the request anonymous, and the authorization rules in
 * {@link buralek.site.backend.common.security.application.config.SecurityConfig}
 * decide: a public request passes, any other gets {@code 401}.
 *
 * <p>Not a Spring bean: Spring Boot registers every {@code Filter} bean as a
 * servlet filter, so a bean would run twice, once outside the security chain.
 * {@code SecurityConfig} creates it with {@code new}.
 */
public class AdminTokenAuthenticationFilter extends OncePerRequestFilter {

    static final String OWNER = "owner";

    private static final String BEARER_PREFIX = "Bearer ";

    private final SecurityContextHolderStrategy securityContextHolderStrategy =
            SecurityContextHolder.getContextHolderStrategy();

    private final byte[] expectedToken;

    public AdminTokenAuthenticationFilter(AdminTokenProperties adminTokenProperties) {
        this.expectedToken = adminTokenProperties.token().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX) && matches(header.substring(BEARER_PREFIX.length()))) {
            SecurityContext context = securityContextHolderStrategy.createEmptyContext();
            context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                    OWNER, null, AuthorityUtils.createAuthorityList("ROLE_OWNER")));
            securityContextHolderStrategy.setContext(context);
        }
        filterChain.doFilter(request, response);
    }

    // MessageDigest.isEqual takes the same time for every wrong token of a given
    // length, so response timing reveals nothing about the token's content.
    private boolean matches(String presentedToken) {
        return MessageDigest.isEqual(expectedToken, presentedToken.getBytes(StandardCharsets.UTF_8));
    }
}
