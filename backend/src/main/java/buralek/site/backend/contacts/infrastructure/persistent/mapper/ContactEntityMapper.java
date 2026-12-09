package buralek.site.backend.contacts.infrastructure.persistent.mapper;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between a {@code contacts} row and the domain model, in both
 * directions. Every column has a matching domain field.
 */
@Component
public class ContactEntityMapper {

    public Contact toDomain(ContactEntity entity) {
        return new ContactBuilder()
                .id(entity.getId())
                .sortOrder(entity.getSortOrder())
                .channel(entity.getChannel())
                .label(entity.getLabel())
                .href(entity.getHref())
                .hint(entity.getHint())
                .state(entity.getState())
                .highPriority(entity.isHighPriority())
                .build();
    }

    public ContactEntity toEntity(Contact contact) {
        return ContactEntity.builder()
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
}
