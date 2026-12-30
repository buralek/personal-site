package buralek.site.backend.transmissions.domain.model;

import org.immutables.value.Value;

import java.time.Duration;

/**
 * How many transmissions the station accepts. A sender is one e-mail address.
 *
 * <p>Build instances with {@code new TransmissionLimitsBuilder()}. The builder
 * rejects a missing attribute; the record constructor does not.
 *
 * @param senderPerWindow the most one sender may send within the window
 * @param senderTotal     the most one sender may ever send; after that, the
 *                        sender is blocked
 * @param sitePerWindow   the most all senders together may send within the
 *                        window
 * @param window          how far back the two window limits look
 */
@Value.Builder
public record TransmissionLimits(
        int senderPerWindow,
        int senderTotal,
        int sitePerWindow,
        Duration window) {
}
