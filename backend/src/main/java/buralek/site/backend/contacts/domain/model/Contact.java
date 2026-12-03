package buralek.site.backend.contacts.domain.model;

import org.immutables.value.Value;

/**
 * One way to reach the station's owner.
 *
 * <p>Holds no view decisions. Each consumer derives its own: the Home card
 * shows only high-priority live channels, the Contacts console shows all.
 *
 * <p>No sort order lives here. A list of contacts carries its order itself.
 *
 * <p>Build instances with {@code ImmutableContact.builder()}. The builder
 * rejects a missing attribute, so a half-built contact cannot exist.
 */
@Value.Immutable
public abstract class Contact {

    /** Stable key, such as {@code github}. */
    public abstract String id();

    /** Short channel name, such as {@code GITHUB}. */
    public abstract String channel();

    /** The address as a reader should see it. */
    public abstract String label();

    /** Where the channel points, protocol included. Empty when it has no address. */
    public abstract String href();

    /** One line on what to expect from this channel. */
    public abstract String hint();

    public abstract ContactState state();

    /** Whether the Home card shows this channel. */
    public abstract boolean highPriority();
}
