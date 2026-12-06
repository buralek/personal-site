package buralek.site.backend.contacts.application.service;

import buralek.site.backend.contacts.application.dto.ContactRequest;
import buralek.site.backend.contacts.application.dto.ContactRequestBuilder;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.application.dto.SavedContactResult;
import buralek.site.backend.contacts.application.mapper.ContactMapper;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import buralek.site.backend.contacts.domain.model.SavedContactBuilder;
import buralek.site.backend.contacts.domain.service.ContactService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactApplicationServiceTest {

    @Mock
    private ContactService contactService;

    @Mock
    private ContactMapper contactMapper;

    @InjectMocks
    private ContactApplicationService contactApplicationService;

    @Test
    @DisplayName("WHEN calling getContacts, THEN the domain contacts are mapped and the response is returned")
    void getContacts1() {
        List<Contact> contacts = List.of(buildContact());
        ContactsResponse response = new ContactsResponseBuilder().contacts(List.of()).build();
        when(contactService.getContacts()).thenReturn(contacts);
        when(contactMapper.toContactsResponse(contacts)).thenReturn(response);

        ContactsResponse result = contactApplicationService.getContacts();

        assertThat(result).isSameAs(response);
        verify(contactMapper).toContactsResponse(contacts);
    }

    @Test
    @DisplayName("WHEN calling getContact, THEN the domain contact is mapped and the response is returned")
    void getContact1() {
        Contact contact = buildContact();
        ContactResponse response = buildContactResponse();
        when(contactService.getContact("email")).thenReturn(contact);
        when(contactMapper.toContactResponse(contact)).thenReturn(response);

        ContactResponse result = contactApplicationService.getContact("email");

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling putContact, THEN the path id and request reach the domain and the created flag comes back")
    void putContact1() {
        ContactRequest request = buildContactRequest();
        Contact contact = buildContact();
        ContactResponse response = buildContactResponse();
        when(contactMapper.toContact("email", request)).thenReturn(contact);
        when(contactService.putContact(contact))
                .thenReturn(new SavedContactBuilder().contact(contact).created(true).build());
        when(contactMapper.toContactResponse(contact)).thenReturn(response);

        SavedContactResult result = contactApplicationService.putContact("email", request);

        assertThat(result.contact()).isSameAs(response);
        assertThat(result.created()).isTrue();
    }

    @Test
    @DisplayName("WHEN putContact replaces a contact, THEN the result says it was not created")
    void putContact2() {
        ContactRequest request = buildContactRequest();
        Contact contact = buildContact();
        when(contactMapper.toContact("email", request)).thenReturn(contact);
        when(contactService.putContact(contact))
                .thenReturn(new SavedContactBuilder().contact(contact).created(false).build());
        when(contactMapper.toContactResponse(contact)).thenReturn(buildContactResponse());

        SavedContactResult result = contactApplicationService.putContact("email", request);

        assertThat(result.created()).isFalse();
    }

    @Test
    @DisplayName("WHEN calling deleteContact, THEN the domain deletes the id")
    void deleteContact1() {
        contactApplicationService.deleteContact("email");

        verify(contactService).deleteContact("email");
    }

    private static Contact buildContact() {
        return new ContactBuilder()
                .id("email")
                .sortOrder(1)
                .channel("EMAIL")
                .label("email-label")
                .href("mailto:owner@site.test")
                .hint("email-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();
    }

    private static ContactRequest buildContactRequest() {
        return new ContactRequestBuilder()
                .channel("EMAIL")
                .label("email-label")
                .href("mailto:owner@site.test")
                .hint("email-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .sortOrder(1)
                .build();
    }

    private static ContactResponse buildContactResponse() {
        return new ContactResponseBuilder()
                .id("email")
                .sortOrder(1)
                .channel("EMAIL")
                .label("email-label")
                .href("mailto:owner@site.test")
                .hint("email-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build();
    }
}
