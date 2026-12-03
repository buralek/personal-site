package buralek.site.backend.contacts.application.service;

import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.mapper.ContactMapper;
import buralek.site.backend.contacts.domain.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The contacts use case: reads the domain and shapes it for the wire.
 */
@Service
@RequiredArgsConstructor
public class ContactApplicationService {

    private final ContactService contactService;
    private final ContactMapper contactMapper;

    public ContactsResponse getContacts() {
        return contactMapper.toContactsResponse(contactService.getContacts());
    }
}
