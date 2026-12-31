package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

import java.util.List;

/**
 * The contribution heat grid on the wire, read live from GitHub.
 */
@Value.Builder
@Schema(description = "The contribution heat grid and the total printed above it.")
public record CommitActivityResponse(
        @Schema(description = "Contributions across the 91 days the grid covers.", example = "214")
        int total,

        @Schema(description = "One intensity per day, oldest first. 91 values: 13 whole weeks from Sunday to Saturday, "
                + "the current week last. A day without contributions, or still to come, is 0.1; "
                + "any other day is from 0.4 to 1, and the busiest day is 1.")
        List<Double> heatmap) {

    public CommitActivityResponse {
        heatmap = List.copyOf(heatmap);
    }
}
