package buralek.site.backend.common.security.application.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The owner's bearer token, which every write except
 * {@code POST /transmissions} must carry.
 *
 * <p>Supplied by the deployment, never baked into the build. The property has
 * no default, so a missing token fails startup instead of leaving writes open.
 * The minimum length rejects a short token, so a weak one cannot be configured
 * by accident.
 */
@Validated
@ConfigurationProperties("site.admin")
public record AdminTokenProperties(@NotBlank @Size(min = 32) String token) {

    /** Keeps the token out of logs and failure messages. */
    @Override
    public String toString() {
        return "AdminTokenProperties[token=***]";
    }
}
