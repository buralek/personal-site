package buralek.site.backend.common.cors.application.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Browser origins allowed to call this API.
 *
 * <p>Supplied by the deployment, never baked into the build. Each entry is a bare
 * origin — scheme, host and optional port, no path — and the pattern rejects
 * {@code *} anywhere, so a wildcard cannot be configured even by accident. An
 * empty list fails startup: an API that silently rejects every browser call is
 * harder to diagnose than one that refuses to boot.
 */
@Validated
@ConfigurationProperties("site.cors")
public record CorsProperties(
        @NotEmpty List<@Pattern(regexp = "^https?://[^*/]+$") String> allowedOrigins) {
}
