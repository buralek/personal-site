package buralek.site.backend.contacts.application.dto;

import buralek.site.backend.contacts.domain.model.ContactState;
import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

/**
 * One contact channel on the wire.
 *
 * <p>Component names are camelCase; the global snake_case strategy writes
 * {@code highPriority} as {@code high_priority}. Renaming a component changes
 * the API.
 */
@Value.Builder
@Schema(description = "One way to reach the station's owner.")
public record ContactResponse(
        @Schema(description = "Stable key, such as github.", example = "github")
        String id,

        @Schema(description = "Position in the list readers see. Two contacts may share one; ties sort by id.",
                example = "2")
        int sortOrder,

        @Schema(description = "Short channel name.", example = "GITHUB")
        String channel,

        @Schema(description = "The address as a reader should see it.", example = "github.com/buralek")
        String label,

        @Schema(description = "Where the channel points, protocol included. Empty when the channel has no address.",
                example = "https://github.com/buralek")
        String href,

        @Schema(description = "One line on what to expect from this channel.", example = "for code & issues")
        String hint,

        @Schema(description = "Whether the channel is answering. Only a LIVE channel with an href is a link.")
        ContactState state,

        @Schema(description = "Whether the Home page's card shows this channel.")
        boolean highPriority) {
}
