package buralek.site.backend.contacts.infrastructure.persistent.adapter;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import buralek.site.backend.contacts.infrastructure.persistent.mapper.ContactEntityMapper;
import buralek.site.backend.contacts.infrastructure.persistent.repository.ContactJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data method the
// adapter calls and that it maps each row. Whether Postgres sorts or saves as
// expected needs a real database, which a unit test does not start.
@ExtendWith(MockitoExtension.class)
class ContactPersistentRepositoryTest {

    @Mock
    private ContactJpaRepository contactJpaRepository;

    @Mock
    private ContactEntityMapper contactEntityMapper;

    @InjectMocks
    private ContactPersistentRepository contactPersistentRepository;

    @Test
    @DisplayName("WHEN calling findAll, THEN the query ordered by sort_order and id runs and each row is mapped in the order returned")
    void findAll1() {
        ContactEntity first = buildEntity("email", 1);
        ContactEntity second = buildEntity("post", 2);
        Contact firstContact = buildContact("email", 1);
        Contact secondContact = buildContact("post", 2);
        when(contactJpaRepository.findAllByOrderBySortOrderAscIdAsc()).thenReturn(List.of(first, second));
        when(contactEntityMapper.toDomain(first)).thenReturn(firstContact);
        when(contactEntityMapper.toDomain(second)).thenReturn(secondContact);

        List<Contact> result = contactPersistentRepository.findAll();

        assertThat(result).containsExactly(firstContact, secondContact);
        verify(contactJpaRepository).findAllByOrderBySortOrderAscIdAsc();
    }

    @Test
    @DisplayName("WHEN the table holds no rows, THEN an empty list is returned")
    void findAll2() {
        when(contactJpaRepository.findAllByOrderBySortOrderAscIdAsc()).thenReturn(List.of());

        List<Contact> result = contactPersistentRepository.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling findById with a known id, THEN the row is mapped to the domain")
    void findById1() {
        ContactEntity entity = buildEntity("email", 1);
        Contact contact = buildContact("email", 1);
        when(contactJpaRepository.findById("email")).thenReturn(Optional.of(entity));
        when(contactEntityMapper.toDomain(entity)).thenReturn(contact);

        Optional<Contact> result = contactPersistentRepository.findById("email");

        assertThat(result).contains(contact);
    }

    @Test
    @DisplayName("WHEN calling findById with an unknown id, THEN an empty Optional is returned")
    void findById2() {
        when(contactJpaRepository.findById("missing")).thenReturn(Optional.empty());

        Optional<Contact> result = contactPersistentRepository.findById("missing");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling existsById, THEN Spring Data's answer is returned")
    void existsById1() {
        when(contactJpaRepository.existsById("email")).thenReturn(true);

        boolean result = contactPersistentRepository.existsById("email");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("WHEN calling save, THEN the contact is mapped to a row, saved, and the stored row is mapped back")
    void save1() {
        Contact contact = buildContact("email", 1);
        ContactEntity entity = buildEntity("email", 1);
        ContactEntity stored = buildEntity("email", 1);
        Contact storedContact = buildContact("email", 1);
        when(contactEntityMapper.toEntity(contact)).thenReturn(entity);
        when(contactJpaRepository.save(entity)).thenReturn(stored);
        when(contactEntityMapper.toDomain(stored)).thenReturn(storedContact);

        Contact result = contactPersistentRepository.save(contact);

        assertThat(result).isSameAs(storedContact);
        verify(contactJpaRepository).save(entity);
    }

    @Test
    @DisplayName("WHEN calling deleteById, THEN Spring Data deletes the id")
    void deleteById1() {
        contactPersistentRepository.deleteById("email");

        verify(contactJpaRepository).deleteById("email");
    }

    private static ContactEntity buildEntity(String id, int sortOrder) {
        return ContactEntity.builder()
                .id(id)
                .sortOrder(sortOrder)
                .channel(id.toUpperCase())
                .label(id + "-label")
                .href("https://" + id + ".test")
                .hint(id + "-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();
    }

    private static Contact buildContact(String id, int sortOrder) {
        return new ContactBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .channel(id.toUpperCase())
                .label(id + "-label")
                .href("https://" + id + ".test")
                .hint(id + "-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();
    }
}
