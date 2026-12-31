package buralek.site.backend.transmissions.domain.model;

import org.immutables.value.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * What the station remembers about one transmission. The sending limits count
 * these records.
 *
 * <p>Never holds the body: the owner's mailbox already does.
 *
 * <p>Build instances with {@code new TransmissionRecordBuilder()}. The builder
 * rejects a missing attribute; the record constructor does not.
 *
 * @param id        identifies the record, so a later save replaces it
 * @param createdAt when the transmission arrived
 * @param status    what became of it
 * @param replyTo   the visitor's e-mail address, as typed
 * @param subject   the transmission's subject
 */
@Value.Builder
public record TransmissionRecord(
        UUID id,
        Instant createdAt,
        TransmissionStatus status,
        String replyTo,
        String subject) {
}
