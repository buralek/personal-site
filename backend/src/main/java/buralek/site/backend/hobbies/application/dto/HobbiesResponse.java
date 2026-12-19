package buralek.site.backend.hobbies.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

import java.util.List;

/**
 * The payload of {@code GET /hobbies}.
 *
 * <p>An object around the list, never a bare array, so the collection can
 * later gain a cursor or a total without breaking clients.
 */
@Value.Builder
@Schema(description = "Every hobby, in the order readers see them.")
public record HobbiesResponse(
        @Schema(description = "Every hobby, sorted by sort_order, then id. Clients need not sort.")
        List<HobbyResponse> hobbies) {

    public HobbiesResponse {
        hobbies = List.copyOf(hobbies);
    }
}
