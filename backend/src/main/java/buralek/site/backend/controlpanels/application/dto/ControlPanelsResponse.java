package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

/**
 * The payload of {@code GET /control-panels}.
 *
 * <p>The station has one control panel, so the panel is served as its own
 * representation: these four fields at the top level, no wrapper and no
 * array. The global snake_case strategy writes {@code stationState} as
 * {@code station_state}.
 *
 * <p>The two GitHub readings are written as {@code null} together when GitHub
 * cannot be read: the keys are never omitted.
 */
@Value.Builder
@Schema(description = "The station's one control panel: four instrument readings.")
public record ControlPanelsResponse(
        @Schema(description = "Stored; the owner replaces it through PUT /control-panels/availability.")
        AvailabilityResponse availability,

        @Schema(description = "Read live from GitHub. Null when GitHub cannot be read.",
                nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable StationStateResponse stationState,

        @Schema(description = "Read live from GitHub. Null when GitHub cannot be read.",
                nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable CommitActivityResponse commitActivity,

        @Schema(description = "Stored; the owner replaces it through PUT /control-panels/stack.")
        StackResponse stack) {
}
