package buralek.site.backend.hobbies.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;

/**
 * The body of {@code PUT /hobbies/{hobby-id}}: every field of one hobby.
 *
 * <p>No {@code id} field: the id comes from the path only, so the two can
 * never disagree.
 *
 * <p>Jackson calls the record constructor directly, so {@code @NotNull} is
 * the only guard against a missing property. That is why the numbers are
 * boxed types.
 */
@Value.Builder
@Schema(description = "Every field of one hobby. A PUT replaces the whole hobby.")
public record HobbyRequest(
        @Schema(description = "Short name.", example = "BOARD GAMES")
        @NotBlank @Size(max = 64)
        String name,

        @Schema(description = "The sub-name under the hobby's name.", example = "Noughts & crosses")
        @NotBlank @Size(max = 64)
        String fullName,

        @Schema(description = "The constellation's figure and its one-line story.",
                example = "A big fan of boardgames.")
        @NotBlank @Size(max = 500)
        String myth,

        @Schema(description = "The chart coordinate.", example = "03h 47m")
        @NotNull @Pattern(regexp = "^[0-9]{2}h [0-9]{2}m$")
        String rightAscension,

        @Schema(description = "Apparent magnitude: lower is brighter. May be negative.", example = "2.4")
        @NotNull
        Double magnitude,

        @Schema(description = "Position in the list readers see. Two hobbies may share one; ties sort by id.",
                example = "1")
        @NotNull @PositiveOrZero
        Integer sortOrder) {
}
