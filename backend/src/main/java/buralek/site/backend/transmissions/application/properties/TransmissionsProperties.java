package buralek.site.backend.transmissions.application.properties;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * How many transmissions the station accepts. Every value is required, so a
 * missing one fails startup. The numbers are boxed, so a missing one is
 * {@code null} and not {@code 0}.
 *
 * @param window            how far back the two window limits look
 * @param senderWindowLimit the most one e-mail address may send within the
 *                          window
 * @param senderTotalLimit  the most one e-mail address may ever send
 * @param siteWindowLimit   the most the whole site sends within the window
 */
@Validated
@ConfigurationProperties("site.transmissions")
public record TransmissionsProperties(
        @NotNull Duration window,
        @NotNull @Positive Integer senderWindowLimit,
        @NotNull @Positive Integer senderTotalLimit,
        @NotNull @Positive Integer siteWindowLimit) {
}
