package buralek.site.backend.common.cors.application.config;

import buralek.site.backend.common.cors.application.properties.CorsProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * CORS policy for the API.
 *
 * <p>The API is served from its own origin, separate from the FE's, because the
 * FE owns client-side routes named after the same things the API serves —
 * {@code /projects}, {@code /hobbies} — and one origin cannot answer a single path
 * with both {@code index.html} and JSON. Every browser call is therefore
 * cross-origin, and the FE's origin has to be allowed here.
 *
 * <p>Applied as a servlet filter at the highest precedence rather than through
 * {@code WebMvcConfigurer#addCorsMappings}: the filter runs before Spring MVC, so
 * error responses and 404s for unmapped paths keep their CORS headers. Without
 * them the browser reports a misleading CORS failure instead of the real status.
 */
@Configuration
@EnableConfigurationProperties(CorsProperties.class)
@RequiredArgsConstructor
public class CorsConfig {

    private static final long MAX_AGE_SECONDS = 3600L;

    private final CorsProperties corsProperties;

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Accept"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(MAX_AGE_SECONDS);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        FilterRegistrationBean<CorsFilter> registration = new FilterRegistrationBean<>(new CorsFilter(source));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
