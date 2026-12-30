package buralek.site.backend.transmissions.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;

/**
 * The body of {@code POST /transmissions}: one message from a visitor.
 *
 * <p>No field names a destination. The owner's address is configuration, so
 * nobody can use this endpoint to e-mail a stranger.
 *
 * <p>Jackson calls the record constructor directly, so the constraints are the
 * only guard against a missing property. That is why {@code copyToSender} is
 * boxed.
 */
@Value.Builder
@Schema(description = "A message to the station's owner.")
public record TransmissionRequest(
        @Schema(description = "Where the owner answers: the sender's e-mail address.",
                example = "visitor@example.com")
        @NotBlank @Email @Size(max = 254)
        String replyTo,

        // The subject becomes an e-mail header, where a line break could start
        // a forged header.
        @Schema(description = "The subject, on one line.", example = "A question about the station")
        @NotBlank @Size(max = 200)
        @Pattern(regexp = "^[^\\u0000-\\u001F\\u007F-\\u009F]*$",
                message = "must be one line without control characters")
        String subject,

        @Schema(description = "The message, as plain text.", example = "How far is the station?")
        @NotBlank @Size(max = 5000)
        String body,

        @Schema(description = "Required, but has no effect today: the station sends no copy.", example = "false")
        @NotNull
        Boolean copyToSender) {
}
