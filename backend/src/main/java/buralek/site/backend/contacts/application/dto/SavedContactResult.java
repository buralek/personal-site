package buralek.site.backend.contacts.application.dto;

import org.immutables.value.Value;

/**
 * What the application service hands the controller after a {@code PUT}.
 *
 * <p>Not a wire type: the controller sends {@code contact} as the body and
 * reads {@code created} to pick {@code 201} or {@code 200}. Hence no
 * {@code @Schema}.
 *
 * @param contact the stored contact, shaped for the wire
 * @param created {@code true} when the id was new
 */
@Value.Builder
public record SavedContactResult(ContactResponse contact, boolean created) {
}
