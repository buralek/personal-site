package buralek.site.backend.contacts.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.SavedContact;
import buralek.site.backend.contacts.domain.model.SavedContactBuilder;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serves and stores the station's contact channels.
 *
 * <p>Returns every channel, including {@code OFF} and low-priority ones.
 * Filtering belongs to each client, because the Home card and the Contacts
 * console show different subsets of the same list.
 *
 * <p>Only a read fails on an unknown id, with {@link ResourceNotFoundException}.
 * Storing creates the contact. Deleting does nothing, because the contact is
 * already gone.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    public List<Contact> getContacts() {
        List<Contact> contacts = contactRepository.findAll();
        log.debug("Found [{}] contacts", contacts.size());
        return contacts;
    }

    public Contact getContact(String id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("contact", id));
    }

    /**
     * Stores the contact under its id, creating or replacing it.
     *
     * <p>The existence check and the save are two calls, so two concurrent
     * writes to a new id could both report {@code created}. The station has
     * one writer, so the race cannot happen in practice.
     */
    public SavedContact putContact(Contact contact) {
        boolean created = !contactRepository.existsById(contact.id());
        Contact saved = contactRepository.save(contact);
        log.info("{} contact [{}]", created ? "Created" : "Replaced", saved.id());
        return new SavedContactBuilder()
                .contact(saved)
                .created(created)
                .build();
    }

    /**
     * Makes sure no contact has the id. An unknown id is not an error: the
     * outcome the caller asked for already holds.
     */
    public void deleteContact(String id) {
        contactRepository.deleteById(id);
        log.info("Deleted contact [{}], if it existed", id);
    }
}
