package buralek.site.backend.contacts.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

import java.util.List;

/**
 * The payload of {@code GET /contacts}.
 *
 * <p>An object around the list, never a bare array, so the collection can
 * later gain a cursor or a total without breaking clients.
 */
@Value.Builder
@Schema(description = "Every contact channel, in the order readers see them.")
public record ContactsResponse(
        @Schema(description = "Every channel, including OFF and low-priority ones. Clients filter.")
        List<ContactResponse> contacts) {

    public ContactsResponse {
        contacts = List.copyOf(contacts);
    }
}
