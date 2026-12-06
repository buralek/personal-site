package buralek.site.backend.contacts.domain.service;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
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
