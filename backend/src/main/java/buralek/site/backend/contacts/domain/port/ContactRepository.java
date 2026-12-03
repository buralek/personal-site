package buralek.site.backend.contacts.domain.port;

import buralek.site.backend.contacts.domain.model.Contact;

import java.util.List;

/**
 * Where the domain reads contacts from. Infrastructure implements it.
 */
public interface ContactRepository {

    /**
     * Every contact, in the order readers see them.
     *
     * <p>The order is part of the result: clients draw rows as listed.
     */
    List<Contact> findAll();
}
