package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * One bar of the stack equalizer on the wire.
 */
@Value.Builder
@Schema(description = "One bar of the stack equalizer.")
public record StackChannelResponse(
        @Schema(description = "The technology.", example = "Java")
        String label,

        @Schema(description = "Self-rated proficiency, 0 to 100.", example = "100")
        int level) {
}
