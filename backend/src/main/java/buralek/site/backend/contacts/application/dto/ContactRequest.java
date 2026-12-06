package buralek.site.backend.contacts.application.dto;

import buralek.site.backend.contacts.domain.model.ContactState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;

/**
 * The body of {@code PUT /contacts/{contact-id}}: every field of one contact.
 *
 * <p>No {@code id} field: the id comes from the path only, so the two can
 * never disagree.
 *
 * <p>Jackson calls the record constructor directly, so {@code @NotNull} is
 * the only guard against a missing property. That is why the boolean and the
 * number are boxed types.
 */
@Value.Builder
@Schema(description = "Every field of one contact. A PUT replaces the whole contact.")
public record ContactRequest(
        @Schema(description = "Short channel name.", example = "GITHUB")
        @NotBlank @Size(max = 32)
        String channel,

        @Schema(description = "The address as a reader should see it.", example = "github.com/buralek")
        @NotBlank @Size(max = 200)
        String label,

        @Schema(description = "Where the channel points: empty, or starting with https://, http:// or mailto:.",
                example = "https://github.com/buralek")
        @NotNull @Size(max = 500) @Pattern(regexp = "^$|^(https?://|mailto:)\\S+$")
        String href,

        @Schema(description = "One line on what to expect from this channel.", example = "for code & issues")
        @NotBlank @Size(max = 200)
        String hint,

        @Schema(description = "Whether the channel is answering.")
        @NotNull
        ContactState state,

        @Schema(description = "Whether the Home page's card shows this channel.")
        @NotNull
        Boolean highPriority,

        @Schema(description = "Position in the list readers see. Two contacts may share one; ties sort by id.",
                example = "2")
        @NotNull @PositiveOrZero
        Integer sortOrder) {
}
