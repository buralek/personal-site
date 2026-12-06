package buralek.site.backend.contacts.infrastructure.persistent.mapper;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContactEntityMapperTest {

    private final ContactEntityMapper contactEntityMapper = new ContactEntityMapper();

    @Test
    @DisplayName("WHEN calling toDomain with a full row, THEN every column reaches the domain model")
    void toDomain1() {
        ContactEntity entity = ContactEntity.builder()
                .id("linkedin")
                .sortOrder(3)
                .channel("LINKEDIN")
                .label("/in/owner")
                .href("https://linkedin.test/in/owner")
                .hint("for work")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();

        Contact result = contactEntityMapper.toDomain(entity);

        assertThat(result).isEqualTo(new ContactBuilder()
                .id("linkedin")
                .sortOrder(3)
                .channel("LINKEDIN")
                .label("/in/owner")
                .href("https://linkedin.test/in/owner")
                .hint("for work")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build());
    }

    @Test
    @DisplayName("WHEN calling toDomain with an empty href and an OFF state, THEN both survive unchanged")
    void toDomain2() {
        ContactEntity entity = ContactEntity.builder()
                .id("post")
                .sortOrder(4)
                .channel("POST")
                .label("Station")
                .href("")
                .hint("no address")
                .state(ContactState.OFF)
                .highPriority(false)
                .build();

        Contact result = contactEntityMapper.toDomain(entity);

        assertThat(result.href()).isEmpty();
        assertThat(result.state()).isEqualTo(ContactState.OFF);
        assertThat(result.highPriority()).isFalse();
    }

    // The entity has no equals, so the comparison walks its fields.
    @Test
    @DisplayName("WHEN calling toEntity, THEN every domain field, sort_order included, reaches the row")
    void toEntity1() {
        Contact contact = new ContactBuilder()
                .id("linkedin")
                .sortOrder(3)
                .channel("LINKEDIN")
                .label("/in/owner")
                .href("https://linkedin.test/in/owner")
                .hint("for work")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();

        ContactEntity result = contactEntityMapper.toEntity(contact);

        assertThat(result).usingRecursiveComparison().isEqualTo(ContactEntity.builder()
                .id("linkedin")
                .sortOrder(3)
                .channel("LINKEDIN")
                .label("/in/owner")
                .href("https://linkedin.test/in/owner")
                .hint("for work")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build());
    }
}
