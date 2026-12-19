package buralek.site.backend.controlpanels.application.dto;

import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * The availability gauge's reading on the wire. {@code GET /control-panels}
 * nests it, and {@code /control-panels/availability} serves it alone.
 */
@Value.Builder
@Schema(description = "How open the station is to new work: the gauge's reading.")
public record AvailabilityResponse(
        @Schema(description = "Which zone the needle sits in.", example = "BUSY")
        AvailabilityLevel level,

        @Schema(description = "The needle's position along the arc, 0 to 100.", example = "80")
        int percent) {
}
