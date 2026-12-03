package buralek.site.backend.contacts.domain.service;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serves the station's contact channels.
 *
 * <p>Returns every channel, including {@code OFF} and low-priority ones.
 * Filtering belongs to each client, because the Home card and the Contacts
 * console show different subsets of the same list.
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
}
