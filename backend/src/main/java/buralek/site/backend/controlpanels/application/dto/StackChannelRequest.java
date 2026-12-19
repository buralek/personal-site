package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;

/**
 * One bar in the body of {@code PUT /control-panels/stack}.
 */
@Value.Builder
@Schema(description = "One bar of the stack equalizer.")
public record StackChannelRequest(
        @Schema(description = "The technology. Unique within the stack.", example = "Java")
        @NotBlank @Size(max = 32)
        String label,

        @Schema(description = "Self-rated proficiency, 0 to 100.", example = "90")
        @NotNull @Min(0) @Max(100)
        Integer level) {
}
