package buralek.site.backend.contacts.domain.model;

import org.immutables.value.Value;

/**
 * The outcome of storing a contact under its id.
 *
 * <p>Build instances with {@code new SavedContactBuilder()}.
 *
 * @param contact the contact as stored
 * @param created {@code true} when the id was new, {@code false} when an
 *                existing contact was replaced
 */
@Value.Builder
public record SavedContact(Contact contact, boolean created) {
}
