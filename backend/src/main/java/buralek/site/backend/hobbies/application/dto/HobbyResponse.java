package buralek.site.backend.hobbies.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * One hobby on the wire.
 *
 * <p>Component names are camelCase; the global snake_case strategy writes
 * {@code fullName} as {@code full_name}. Renaming a component changes the
 * API.
 *
 * <p>Carries no display number. Each client numbers hobbies by their position
 * in the list.
 */
@Value.Builder
@Schema(description = "One of the owner's hobbies, charted as a constellation.")
public record HobbyResponse(
        @Schema(description = "Stable key, such as board-games. A client may draw an id it does not know"
                + " over an empty sky.", example = "board-games")
        String id,

        @Schema(description = "Position in the list readers see. Two hobbies may share one; ties sort by id.",
                example = "1")
        int sortOrder,

        @Schema(description = "Short name.", example = "BOARD GAMES")
        String name,

        @Schema(description = "The sub-name under the hobby's name.", example = "Noughts & crosses")
        String fullName,

        @Schema(description = "The constellation's figure and its one-line story.",
                example = "A big fan of boardgames.")
        String myth,

        @Schema(description = "The chart coordinate.", example = "03h 47m")
        String rightAscension,

        @Schema(description = "Apparent magnitude: lower is brighter.", example = "2.4")
        double magnitude) {
}
