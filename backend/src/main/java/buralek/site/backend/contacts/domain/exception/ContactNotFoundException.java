package buralek.site.backend.contacts.domain.exception;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;

/**
 * No contact has the requested id.
 */
public class ContactNotFoundException extends ResourceNotFoundException {

    public ContactNotFoundException(String contactId) {
        super("contact", contactId);
    }
}
