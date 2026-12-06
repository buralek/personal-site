package buralek.site.backend.contacts.domain.port;

import buralek.site.backend.contacts.domain.model.Contact;

import java.util.List;
import java.util.Optional;

/**
 * Where the domain reads and writes contacts. Infrastructure implements it.
 */
public interface ContactRepository {

    /**
     * Every contact, in the order readers see them: by sort order, then by id.
     *
     * <p>The order is part of the result: clients draw rows as listed.
     */
    List<Contact> findAll();

    Optional<Contact> findById(String id);

    boolean existsById(String id);

    /**
     * Stores the contact under its id. It inserts a new contact or replaces
     * every field of an existing one.
     *
     * @return the contact as stored
     */
    Contact save(Contact contact);

    /** Removes the contact with the id. Does nothing when no contact has it. */
    void deleteById(String id);
}
