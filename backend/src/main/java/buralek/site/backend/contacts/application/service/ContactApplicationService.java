package buralek.site.backend.contacts.application.service;

import buralek.site.backend.contacts.application.dto.ContactRequest;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.SavedContactResult;
import buralek.site.backend.contacts.application.dto.SavedContactResultBuilder;
import buralek.site.backend.contacts.application.mapper.ContactMapper;
import buralek.site.backend.contacts.domain.model.SavedContact;
import buralek.site.backend.contacts.domain.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The contacts use cases: translates between the wire and the domain.
 */
@Service
@RequiredArgsConstructor
public class ContactApplicationService {

    private final ContactService contactService;
    private final ContactMapper contactMapper;

    public ContactsResponse getContacts() {
        return contactMapper.toContactsResponse(contactService.getContacts());
    }

    public ContactResponse getContact(String id) {
        return contactMapper.toContactResponse(contactService.getContact(id));
    }

    public SavedContactResult putContact(String id, ContactRequest request) {
        SavedContact saved = contactService.putContact(contactMapper.toContact(id, request));
        return new SavedContactResultBuilder()
                .contact(contactMapper.toContactResponse(saved.contact()))
                .created(saved.created())
                .build();
    }

    public void deleteContact(String id) {
        contactService.deleteContact(id);
    }
}
