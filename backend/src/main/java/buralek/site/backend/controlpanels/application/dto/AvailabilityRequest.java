package buralek.site.backend.controlpanels.application.dto;

import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.immutables.value.Value;

/**
 * The body of {@code PUT /control-panels/availability}: the whole reading.
 *
 * <p>Jackson calls the record constructor directly, so {@code @NotNull} is
 * the only guard against a missing property. That is why {@code percent} is
 * boxed. An unknown {@code level} fails while Jackson reads the body.
 */
@Value.Builder
@Schema(description = "The availability gauge's reading. A PUT replaces it whole.")
public record AvailabilityRequest(
        @Schema(description = "Which zone the needle sits in.", example = "OPEN")
        @NotNull
        AvailabilityLevel level,

        @Schema(description = "The needle's position along the arc, 0 to 100.", example = "20")
        @NotNull @Min(0) @Max(100)
        Integer percent) {
}
