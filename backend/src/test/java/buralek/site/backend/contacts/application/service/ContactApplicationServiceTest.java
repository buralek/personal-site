package buralek.site.backend.contacts.application.service;

import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.application.mapper.ContactMapper;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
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
        List<Contact> contacts = List.of(new ContactBuilder()
                .id("email")
                .sortOrder(1)
                .channel("EMAIL")
                .label("email-label")
                .href("mailto:owner@site.test")
                .hint("email-hint")
                .state(ContactState.LIVE)
                .highPriority(true)
                .build());
        ContactsResponse response = new ContactsResponseBuilder().contacts(List.of()).build();
        when(contactService.getContacts()).thenReturn(contacts);
        when(contactMapper.toContactsResponse(contacts)).thenReturn(response);

        ContactsResponse result = contactApplicationService.getContacts();

        assertThat(result).isSameAs(response);
        verify(contactMapper).toContactsResponse(contacts);
    }
}
