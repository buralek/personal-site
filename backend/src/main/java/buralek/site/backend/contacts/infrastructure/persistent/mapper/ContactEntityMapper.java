package buralek.site.backend.contacts.infrastructure.persistent.mapper;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import org.springframework.stereotype.Component;

/**
 * Maps a {@code contacts} row to the domain model.
 *
 * <p>{@code sortOrder} is dropped on purpose: the order survives as the
 * position in the returned list, and the domain has no other use for it.
 */
@Component
public class ContactEntityMapper {

    public Contact toDomain(ContactEntity entity) {
        return new ContactBuilder()
                .id(entity.getId())
                .channel(entity.getChannel())
                .label(entity.getLabel())
                .href(entity.getHref())
                .hint(entity.getHint())
                .state(entity.getState())
                .highPriority(entity.isHighPriority())
                .build();
    }
}
