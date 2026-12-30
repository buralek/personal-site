package buralek.site.backend.transmissions.domain.model;

import org.immutables.value.Value;

/**
 * A message a visitor sends to the station's owner.
 *
 * <p>Names no destination: the owner's address is configuration, so no caller
 * can aim a message at someone else.
 *
 * <p>Build instances with {@code new TransmissionBuilder()}. The builder
 * rejects a missing attribute; the record constructor does not.
 *
 * @param replyTo the visitor's e-mail address, which nobody has verified
 * @param subject one line, without control characters
 * @param body    the message itself
 */
@Value.Builder
public record Transmission(String replyTo, String subject, String body) {
}
