package buralek.site.backend.contacts.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.application.service.ContactApplicationService;
import buralek.site.backend.contacts.domain.model.ContactState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so these GET tests also prove that reads need
// no token.
@WebMvcTest(ContactsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=test-admin-token-0123456789abcdef")
class ContactsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactApplicationService contactApplicationService;

    @Test
    @DisplayName("WHEN calling GET /contacts, THEN 200 with every contact in order and snake_case keys")
    void getContacts1() throws Exception {
        ContactsResponse response = new ContactsResponseBuilder()
                .contacts(List.of(
                        buildContactResponse("email", 1, ContactState.LIVE, true),
                        buildContactResponse("post", 2, ContactState.OFF, false)))
                .build();
        when(contactApplicationService.getContacts()).thenReturn(response);

        // STRICT: literal keys, array order and no extra fields. A deserialised
        // object would hide a lost naming strategy.
        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "contacts": [
                            {
                              "id": "email",
                              "sort_order": 1,
                              "channel": "EMAIL-CHANNEL",
                              "label": "email-label",
                              "href": "https://email.test",
                              "hint": "email-hint",
                              "state": "LIVE",
                              "high_priority": true
                            },
                            {
                              "id": "post",
                              "sort_order": 2,
                              "channel": "POST-CHANNEL",
                              "label": "post-label",
                              "href": "https://post.test",
                              "hint": "post-hint",
                              "state": "OFF",
                              "high_priority": false
                            }
                          ]
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN no contacts exist, THEN 200 with an empty contacts array, not a bare array")
    void getContacts2() throws Exception {
        when(contactApplicationService.getContacts())
                .thenReturn(new ContactsResponseBuilder().contacts(List.of()).build());

        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "contacts": [] }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN the application service fails, THEN 500 as problem+json without the exception message")
    void getContacts3() throws Exception {
        when(contactApplicationService.getContacts()).thenThrow(new IllegalStateException("db password is hunter2"));

        mockMvc.perform(get("/contacts"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    private static ContactResponse buildContactResponse(String id, int sortOrder, ContactState state,
                                                        boolean highPriority) {
        return new ContactResponseBuilder()
                .id(id)
                .sortOrder(sortOrder)
                .channel(id.toUpperCase() + "-CHANNEL")
                .label(id + "-label")
                .href("https://" + id + ".test")
                .hint(id + "-hint")
                .state(state)
                .highPriority(highPriority)
                .build();
    }
}
