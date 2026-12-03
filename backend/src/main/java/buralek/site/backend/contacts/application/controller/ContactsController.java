package buralek.site.backend.contacts.application.controller;

import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.service.ContactApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves {@code /contacts}, at the root of the API host: no {@code /api}
 * prefix and no version segment.
 */
@Validated
@RestController
@RequiredArgsConstructor
@Tag(name = "Contacts", description = "The station's contact channels.")
public class ContactsController {

    private final ContactApplicationService contactApplicationService;

    @GetMapping(path = "/contacts", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List every contact channel",
            description = "Serves every channel, including OFF and low-priority ones, in display order.")
    public ContactsResponse getContacts() {
        return contactApplicationService.getContacts();
    }
}
