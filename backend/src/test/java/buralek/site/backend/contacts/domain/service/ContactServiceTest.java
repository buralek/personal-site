package buralek.site.backend.contacts.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import buralek.site.backend.contacts.domain.model.SavedContact;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactService contactService;

    @Test
    @DisplayName("WHEN calling getContacts, THEN every contact from the port is returned in the port's order")
    void getContacts1() {
        List<Contact> contacts = List.of(
                buildContact("post", ContactState.OFF, false),
                buildContact("email", ContactState.LIVE, true));
        when(contactRepository.findAll()).thenReturn(contacts);

        List<Contact> result = contactService.getContacts();

        assertThat(result).containsExactlyElementsOf(contacts);
    }

    @Test
    @DisplayName("WHEN the port holds no contacts, THEN an empty list is returned")
    void getContacts2() {
        when(contactRepository.findAll()).thenReturn(List.of());

        List<Contact> result = contactService.getContacts();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling getContact with a known id, THEN that contact is returned")
    void getContact1() {
        Contact contact = buildContact("email", ContactState.LIVE, true);
        when(contactRepository.findById("email")).thenReturn(Optional.of(contact));

        Contact result = contactService.getContact("email");

        assertThat(result).isEqualTo(contact);
    }

    @Test
    @DisplayName("WHEN calling getContact with an unknown id, THEN ResourceNotFoundException names the contact and the id")
    void getContact2() {
        when(contactRepository.findById("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> contactService.getContact("missing"));

        assertThat(exception.getResourceType()).isEqualTo("contact");
        assertThat(exception.getResourceId()).isEqualTo("missing");
    }

    @Test
    @DisplayName("WHEN calling putContact with a new id, THEN the contact is saved and reported as created")
    void putContact1() {
        Contact contact = buildContact("telegram", ContactState.LIVE, false);
        when(contactRepository.existsById("telegram")).thenReturn(false);
        when(contactRepository.save(contact)).thenReturn(contact);

        SavedContact result = contactService.putContact(contact);

        assertThat(result.contact()).isEqualTo(contact);
        assertThat(result.created()).isTrue();
        verify(contactRepository).save(contact);
    }

    @Test
    @DisplayName("WHEN calling putContact with an existing id, THEN the contact is saved and reported as replaced")
    void putContact2() {
        Contact contact = buildContact("email", ContactState.OFF, false);
        when(contactRepository.existsById("email")).thenReturn(true);
        when(contactRepository.save(contact)).thenReturn(contact);

        SavedContact result = contactService.putContact(contact);

        assertThat(result.created()).isFalse();
        verify(contactRepository).save(contact);
    }

    @Test
    @DisplayName("WHEN the port returns a stored contact that differs from the input, THEN the stored one is returned")
    void putContact3() {
        Contact contact = buildContact("email", ContactState.LIVE, true);
        Contact stored = buildContact("email", ContactState.OFF, false);
        when(contactRepository.existsById("email")).thenReturn(true);
        when(contactRepository.save(contact)).thenReturn(stored);

        SavedContact result = contactService.putContact(contact);

        assertThat(result.contact()).isEqualTo(stored);
    }

    @Test
    @DisplayName("WHEN calling deleteContact with a known id, THEN the port deletes it")
    void deleteContact1() {
        contactService.deleteContact("email");

        verify(contactRepository).deleteById("email");
    }

    @Test
    @DisplayName("WHEN calling deleteContact with an unknown id, THEN no exception and no existence check, only the delete")
    void deleteContact2() {
        contactService.deleteContact("missing");

        verify(contactRepository).deleteById("missing");
        verifyNoMoreInteractions(contactRepository);
    }

    private static Contact buildContact(String id, ContactState state, boolean highPriority) {
        return new ContactBuilder()
                .id(id)
                .sortOrder(1)
                .channel(id.toUpperCase() + "-CHANNEL")
                .label(id + "-label")
                .href("https://" + id + ".test")
                .hint(id + "-hint")
                .state(state)
                .highPriority(highPriority)
                .build();
    }
}
