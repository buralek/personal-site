package buralek.site.backend.contacts.application.mapper;

import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.domain.model.Contact;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Maps contacts from the domain model to the wire.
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
                .channel(contact.channel())
                .label(contact.label())
                .href(contact.href())
                .hint(contact.hint())
                .state(contact.state())
                .highPriority(contact.highPriority())
                .build();
    }
}
