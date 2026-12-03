package buralek.site.backend.contacts.domain.model;

/**
 * Whether a contact channel is currently answering.
 *
 * <p>The constant names are the wire values ({@code LIVE}, {@code OFF}), so
 * renaming a constant changes the API.
 */
public enum ContactState {
    LIVE,
    OFF
}
