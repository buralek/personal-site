package buralek.site.backend.contacts.application.mapper;

import buralek.site.backend.contacts.application.dto.ContactRequestBuilder;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.model.ContactBuilder;
import buralek.site.backend.contacts.domain.model.ContactState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContactMapperTest {

    private final ContactMapper contactMapper = new ContactMapper();

    @Test
    @DisplayName("WHEN calling toContactResponse, THEN every field is copied")
    void toContactResponse1() {
        Contact contact = buildContact("github", ContactState.OFF, false);

        ContactResponse result = contactMapper.toContactResponse(contact);

        assertThat(result).isEqualTo(new ContactResponseBuilder()
                .id("github")
                .sortOrder(1)
                .channel("GITHUB-CHANNEL")
                .label("github-label")
                .href("https://github.test")
                .hint("github-hint")
                .state(ContactState.OFF)
                .highPriority(false)
                .build());
    }

    @Test
    @DisplayName("WHEN calling toContactsResponse with several contacts, THEN the list order is kept")
    void toContactsResponse1() {
        List<Contact> contacts = List.of(
                buildContact("post", ContactState.OFF, false),
                buildContact("email", ContactState.LIVE, true),
                buildContact("github", ContactState.LIVE, true));

        ContactsResponse result = contactMapper.toContactsResponse(contacts);

        assertThat(result.contacts())
                .extracting(ContactResponse::id)
                .containsExactly("post", "email", "github");
    }

    @Test
    @DisplayName("WHEN calling toContactsResponse with no contacts, THEN the response holds an empty list")
    void toContactsResponse2() {
        ContactsResponse result = contactMapper.toContactsResponse(List.of());

        assertThat(result.contacts()).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling toContact, THEN the path id and every request field reach the domain model")
    void toContact1() {
        Contact result = contactMapper.toContact("telegram", new ContactRequestBuilder()
                .channel("TELEGRAM")
                .label("@owner")
                .href("https://t.me/owner")
                .hint("quick questions")
                .state(ContactState.OFF)
                .highPriority(false)
                .sortOrder(7)
                .build());

        assertThat(result).isEqualTo(new ContactBuilder()
                .id("telegram")
                .sortOrder(7)
                .channel("TELEGRAM")
                .label("@owner")
                .href("https://t.me/owner")
                .hint("quick questions")
                .state(ContactState.OFF)
                .highPriority(false)
                .build());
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
