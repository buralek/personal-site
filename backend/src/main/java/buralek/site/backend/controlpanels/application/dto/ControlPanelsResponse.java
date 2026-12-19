package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * The payload of {@code GET /control-panels}.
 *
 * <p>The station has one control panel, so the panel is served as its own
 * representation: these four fields at the top level, no wrapper and no
 * array. The global snake_case strategy writes {@code stationState} as
 * {@code station_state}.
 */
@Value.Builder
@Schema(description = "The station's one control panel: four instrument readings.")
public record ControlPanelsResponse(
        @Schema(description = "Stored; the owner replaces it through PUT /control-panels/availability.")
        AvailabilityResponse availability,

        @Schema(description = "Read live from GitHub.")
        StationStateResponse stationState,

        @Schema(description = "Read live from GitHub.")
        CommitActivityResponse commitActivity,

        @Schema(description = "Stored; the owner replaces it through PUT /control-panels/stack.")
        StackResponse stack) {
}
