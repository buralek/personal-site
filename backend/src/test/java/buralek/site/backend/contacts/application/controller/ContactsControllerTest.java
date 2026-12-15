package buralek.site.backend.contacts.application.controller;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.contacts.application.dto.ContactRequest;
import buralek.site.backend.contacts.application.dto.ContactRequestBuilder;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactResponseBuilder;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponseBuilder;
import buralek.site.backend.contacts.application.dto.SavedContactResultBuilder;
import buralek.site.backend.contacts.application.service.ContactApplicationService;
import buralek.site.backend.contacts.domain.model.ContactState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The real security chain runs, so the GET tests also prove that reads need no
// token, and the write tests prove that writes do.
@WebMvcTest(ContactsController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "site.admin.token=" + ContactsControllerTest.TOKEN)
class ContactsControllerTest {

    static final String TOKEN = "test-admin-token-0123456789abcdef";
    private static final String BEARER = "Bearer " + TOKEN;

    // Literal snake_case keys: a request built from an object would hide a
    // lost naming strategy.
    private static final String VALID_REQUEST = """
            {
              "channel": "TELEGRAM",
              "label": "@owner",
              "href": "https://t.me/owner",
              "hint": "quick questions",
              "state": "LIVE",
              "high_priority": false,
              "sort_order": 5
            }
            """;

    private static final String TELEGRAM_RESPONSE = """
            {
              "id": "telegram",
              "sort_order": 5,
              "channel": "TELEGRAM",
              "label": "@owner",
              "href": "https://t.me/owner",
              "hint": "quick questions",
              "state": "LIVE",
              "high_priority": false
            }
            """;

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

    @Test
    @DisplayName("WHEN calling GET /contacts/{contact-id} without a token, THEN 200 with the contact")
    void getContact1() throws Exception {
        when(contactApplicationService.getContact("telegram")).thenReturn(buildTelegramResponse());

        mockMvc.perform(get("/contacts/telegram"))
                .andExpect(status().isOk())
                .andExpect(content().json(TELEGRAM_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN no contact has the id, THEN 404 as problem+json with the fixed detail")
    void getContact2() throws Exception {
        when(contactApplicationService.getContact("missing")).thenThrow(new ResourceNotFoundException("contact", "missing"));

        mockMvc.perform(get("/contacts/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The requested resource does not exist."));
    }

    @Test
    @DisplayName("WHEN the path id breaks the pattern, THEN 400 naming contact-id and the service is not called")
    void getContact3() throws Exception {
        mockMvc.perform(get("/contacts/Bad_Id"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("contact-id"));
        verifyNoInteractions(contactApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for a new id, THEN 201 with an absolute Location and the stored contact")
    void putContact1() throws Exception {
        when(contactApplicationService.putContact("telegram", buildTelegramRequest()))
                .thenReturn(new SavedContactResultBuilder().contact(buildTelegramResponse()).created(true).build());

        mockMvc.perform(put("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/contacts/telegram"))
                .andExpect(content().json(TELEGRAM_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT with the token for an existing id, THEN 200 without a Location header")
    void putContact2() throws Exception {
        when(contactApplicationService.putContact("telegram", buildTelegramRequest()))
                .thenReturn(new SavedContactResultBuilder().contact(buildTelegramResponse()).created(false).build());

        mockMvc.perform(put("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(content().json(TELEGRAM_RESPONSE, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("WHEN calling PUT without a token, THEN 401 as problem+json with WWW-Authenticate: Bearer")
    void putContact3() throws Exception {
        mockMvc.perform(put("/contacts/telegram")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(contactApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a wrong token, THEN 401 and the service is not called")
    void putContact4() throws Exception {
        mockMvc.perform(put("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token-0123456789abcdefghijkl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(contactApplicationService);
    }

    @Test
    @DisplayName("WHEN the body lacks high_priority, THEN 400 naming the field in snake_case")
    void putContact5() throws Exception {
        String request = VALID_REQUEST.replace("\"high_priority\": false,", "");

        mockMvc.perform(put("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("high_priority"));
        verifyNoInteractions(contactApplicationService);
    }

    @Test
    @DisplayName("WHEN href uses another scheme, THEN 400 naming href and the value is not echoed")
    void putContact6() throws Exception {
        String request = VALID_REQUEST.replace("https://t.me/owner", "javascript:alert(1)");

        mockMvc.perform(put("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("href"))
                .andExpect(content().string(not(containsString("javascript:alert(1)"))));
        verifyNoInteractions(contactApplicationService);
    }

    @Test
    @DisplayName("WHEN calling PUT with a path id that breaks the pattern, THEN 400 naming contact-id")
    void putContact7() throws Exception {
        mockMvc.perform(put("/contacts/Bad_Id")
                        .header(HttpHeaders.AUTHORIZATION, BEARER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("contact-id"));
        verifyNoInteractions(contactApplicationService);
    }

    // The controller has no "known or unknown" branch: the service decides, and
    // ContactServiceTest covers both ids.
    @Test
    @DisplayName("WHEN calling DELETE with the token, THEN 204 with no body and the service deletes the id")
    void deleteContact1() throws Exception {
        mockMvc.perform(delete("/contacts/telegram")
                        .header(HttpHeaders.AUTHORIZATION, BEARER))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(contactApplicationService).deleteContact("telegram");
    }

    @Test
    @DisplayName("WHEN calling DELETE without a token, THEN 401 and the service is not called")
    void deleteContact2() throws Exception {
        mockMvc.perform(delete("/contacts/telegram"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(contactApplicationService);
    }

    private static ContactRequest buildTelegramRequest() {
        return new ContactRequestBuilder()
                .channel("TELEGRAM")
                .label("@owner")
                .href("https://t.me/owner")
                .hint("quick questions")
                .state(ContactState.LIVE)
                .highPriority(false)
                .sortOrder(5)
                .build();
    }

    private static ContactResponse buildTelegramResponse() {
        return new ContactResponseBuilder()
                .id("telegram")
                .sortOrder(5)
                .channel("TELEGRAM")
                .label("@owner")
                .href("https://t.me/owner")
                .hint("quick questions")
                .state(ContactState.LIVE)
                .highPriority(false)
                .build();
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
