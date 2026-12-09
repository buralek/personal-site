package buralek.site.backend.contacts.application.mapper;

import buralek.site.backend.contacts.application.dto.ContactRequest;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Maps contacts between the wire and the domain model, in both directions.
 */
@Service
public class ContactMapper {

    /** Keeps the list order: clients draw rows as listed. */
    public ContactsResponse toContactsResponse(List<Contact> contacts) {
        return new ContactsResponseBuilder()
                .contacts(contacts.stream().map(this::toContactResponse).toList())
                .build();
    }

    public ContactResponse toContactResponse(Contact contact) {
        return new ContactResponseBuilder()
                .id(contact.id())
                .sortOrder(contact.sortOrder())
                .channel(contact.channel())
                .label(contact.label())
                .href(contact.href())
                .hint(contact.hint())
                .state(contact.state())
                .highPriority(contact.highPriority())
                .build();
    }

    /**
     * Builds the domain contact from the path id and a validated request. The
     * request has no id of its own.
     */
    public Contact toContact(String id, ContactRequest request) {
        return new ContactBuilder()
                .id(id)
                .sortOrder(request.sortOrder())
                .channel(request.channel())
                .label(request.label())
                .href(request.href())
                .hint(request.hint())
                .state(request.state())
                .highPriority(request.highPriority())
                .build();
    }
}
