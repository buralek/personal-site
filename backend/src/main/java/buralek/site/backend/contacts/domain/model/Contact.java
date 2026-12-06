package buralek.site.backend.contacts.domain.model;

import org.immutables.value.Value;

/**
 * One way to reach the station's owner.
 *
 * <p>Holds no view decisions. Each consumer derives its own: the Home card
 * shows only high-priority live channels, the Contacts console shows all.
 *
 * <p>Build instances with {@code new ContactBuilder()}. The builder rejects a
 * missing attribute; the record constructor does not.
 *
 * @param id           stable key, such as {@code github}
 * @param sortOrder    position in the list readers see; two contacts may share one
 * @param channel      short channel name, such as {@code GITHUB}
 * @param label        the address as a reader should see it
 * @param href         where the channel points, protocol included; empty when it has no address
 * @param hint         one line on what to expect from this channel
 * @param state        whether the channel is answering
 * @param highPriority whether the Home card shows this channel
 */
@Value.Builder
public record Contact(
        String id,
        int sortOrder,
        String channel,
        String label,
        String href,
        String hint,
        ContactState state,
        boolean highPriority) {
}
