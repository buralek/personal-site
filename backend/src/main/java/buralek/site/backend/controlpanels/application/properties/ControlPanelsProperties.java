package buralek.site.backend.controlpanels.application.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.ZoneId;

/**
 * How the control panel reads its live readings. Every value is required, so
 * a missing one fails startup.
 *
 * @param timeZone where "this week" starts: Monday 00:00 in this zone; the
 *                 heatmap's days end at midnight in it too
 * @param cacheTtl how long the panel reuses one GitHub answer
 */
@Validated
@ConfigurationProperties("site.control-panels")
public record ControlPanelsProperties(@NotNull ZoneId timeZone, @NotNull Duration cacheTtl) {
}
