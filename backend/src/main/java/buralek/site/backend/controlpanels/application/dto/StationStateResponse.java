package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

/**
 * The CRT readout on the wire, read live from GitHub.
 *
 * <p>The two test counts are written as {@code null} when the latest
 * completed build has no test report: the keys are never omitted.
 */
@Value.Builder
@Schema(description = "The CRT readout: the configured GitHub repository's live state.")
public record StationStateResponse(
        @Schema(description = "The GitHub repository's name.", example = "personal-site")
        String project,

        @Schema(description = "The branch whose builds give the status.", example = "main")
        String branch,

        @Schema(description = "Commits since Monday 00:00, on every branch, each counted once.", example = "12")
        int commitsThisWeek,

        @Schema(description = "Tests that passed in the latest completed build. Null when it has no test report.",
                example = "382", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Integer testsPassing,

        @Schema(description = "Tests that ran in the latest completed build. Null when it has no test report.",
                example = "384", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Integer testsTotal,

        @Schema(description = "The latest build's state: in progress, succeeded, failed or unknown.",
                example = "succeeded")
        String status) {
}
