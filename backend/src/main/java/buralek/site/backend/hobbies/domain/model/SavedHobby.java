package buralek.site.backend.hobbies.domain.model;

import org.immutables.value.Value;

/**
 * The outcome of storing a hobby under its id.
 *
 * <p>Build instances with {@code new SavedHobbyBuilder()}.
 *
 * @param hobby   the hobby as stored
 * @param created {@code true} when the id was new, {@code false} when an
 *                existing hobby was replaced
 */
@Value.Builder
public record SavedHobby(Hobby hobby, boolean created) {
}
