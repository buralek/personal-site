package buralek.site.backend.common.security.application.config;

import buralek.site.backend.common.security.application.filter.AdminTokenAuthenticationFilter;
import buralek.site.backend.common.security.application.properties.AdminTokenProperties;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * Who may call what.
 *
 * <ul>
 *   <li>Public reads are listed one by one, by method and path. Each feature
 *       adds its own line.</li>
 *   <li>{@code POST /transmissions} is the one public write: a visitor sends
 *       a message without a token.</li>
 *   <li>Every other request needs the owner's bearer token, checked by
 *       {@link AdminTokenAuthenticationFilter}. That includes a {@code GET}
 *       nobody listed, so a forgotten rule answers {@code 401} instead of
 *       leaking data. An unknown path also answers {@code 401}, not
 *       {@code 404}, to a caller without the token.</li>
 *   <li>The actuator endpoints stay open. They listen on the management port,
 *       which is never routed publicly.</li>
 *   <li>The OpenAPI spec and the Swagger UI are public reads on the API host.
 *       They describe what anyone can already call; a write that needs
 *       the token still needs it there.</li>
 * </ul>
 *
 * <p>The API keeps no session, so there is no CSRF protection, form login or
 * HTTP Basic. A write carries no cookie, so CSRF has nothing to forge.
 *
 * <p>{@link buralek.site.backend.common.cors.application.config.CorsConfig}'s filter
 * runs before this chain, so a {@code 401} still
 * carries the CORS headers.
 */
@Configuration
@EnableConfigurationProperties(AdminTokenProperties.class)
@SecurityScheme(name = SecurityConfig.BEARER_SCHEME, type = SecuritySchemeType.HTTP, scheme = "bearer",
        description = "The owner's admin token. Reads and POST /transmissions do not need it; every other write does.")
@RequiredArgsConstructor
public class SecurityConfig {

    /** The OpenAPI name of the bearer scheme. A write operation names it in {@code @SecurityRequirement}. */
    public static final String BEARER_SCHEME = "bearer";

    private static final String[] API_DOCS_PATHS = {"/openapi", "/openapi/**", "/swagger-ui", "/swagger-ui/**"};

    static final String UNAUTHORIZED_DETAIL = "This request needs a valid bearer token.";

    private final AdminTokenProperties adminTokenProperties;
    private final JsonMapper jsonMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                        // An error dispatch to /error follows a request that this
                        // chain already let through, so it must not be denied twice.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/contacts", "/contacts/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/hobbies", "/hobbies/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/projects", "/projects/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/control-panels", "/control-panels/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/cvs").permitAll()
                        // A GET rule does not cover HEAD. The FE asks with HEAD
                        // whether a CV exists before it offers the download.
                        .requestMatchers(HttpMethod.HEAD, "/cvs").permitAll()
                        .requestMatchers(HttpMethod.POST, "/transmissions").permitAll()
                        .requestMatchers(HttpMethod.GET, API_DOCS_PATHS).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new AdminTokenAuthenticationFilter(adminTokenProperties),
                        AnonymousAuthenticationFilter.class)
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(this::writeUnauthorized))
                .build();
    }

    /**
     * Answers a rejected request with {@code 401} as a {@link ProblemDetail},
     * like every other error the API sends. The filter chain runs before Spring
     * MVC, so {@code ApiExceptionHandler} never sees this failure.
     */
    private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response,
                                   AuthenticationException exception) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, UNAUTHORIZED_DETAIL);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), problem);
    }
}
