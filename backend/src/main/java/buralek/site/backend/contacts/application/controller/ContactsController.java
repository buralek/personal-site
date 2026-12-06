package buralek.site.backend.contacts.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.contacts.application.dto.ContactRequest;
import buralek.site.backend.contacts.application.dto.ContactResponse;
import buralek.site.backend.contacts.application.dto.ContactsResponse;
import buralek.site.backend.contacts.application.dto.SavedContactResult;
import buralek.site.backend.contacts.application.service.ContactApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Serves {@code /contacts}, at the root of the API host: no {@code /api}
 * prefix and no version segment.
 *
 * <p>Reads are public. {@code PUT} and {@code DELETE} need the owner's bearer
 * token, which {@link SecurityConfig} enforces before a request gets here.
 *
 * <p>No class-level {@code @Validated}: it would switch off Spring MVC's own
 * parameter validation, and an invalid path id would then end as a
 * {@code 500} instead of a {@code 400}.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Contacts", description = "The station's contact channels.")
public class ContactsController {

    private static final String CONTACT_ID_PATTERN = "^[a-z][a-z0-9-]*$";
    private static final int CONTACT_ID_MAX_LENGTH = 64;

    private final ContactApplicationService contactApplicationService;

    @GetMapping(path = "/contacts", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List every contact channel",
            description = "Serves every channel, including OFF and low-priority ones, in display order.")
    public ContactsResponse getContacts() {
        return contactApplicationService.getContacts();
    }

    @GetMapping(path = "/contacts/{contact-id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read one contact channel", description = "Answers 404 when no contact has the id.")
    public ContactResponse getContact(
            @PathVariable("contact-id")
            @Pattern(regexp = CONTACT_ID_PATTERN) @Size(max = CONTACT_ID_MAX_LENGTH)
            String contactId) {
        return contactApplicationService.getContact(contactId);
    }

    @PutMapping(path = "/contacts/{contact-id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Create or replace one contact channel",
            description = "Answers 201 with a Location header when the id was new, 200 when it replaced a contact.")
    public ResponseEntity<ContactResponse> putContact(
            @PathVariable("contact-id")
            @Pattern(regexp = CONTACT_ID_PATTERN) @Size(max = CONTACT_ID_MAX_LENGTH)
            String contactId,
            @Valid @RequestBody ContactRequest request) {
        SavedContactResult result = contactApplicationService.putContact(contactId, request);
        if (result.created()) {
            return ResponseEntity
                    .created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                    .body(result.contact());
        }
        return ResponseEntity.ok(result.contact());
    }

    @DeleteMapping("/contacts/{contact-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Delete one contact channel",
            description = "Always answers 204, also when no contact had the id.")
    public void deleteContact(
            @PathVariable("contact-id")
            @Pattern(regexp = CONTACT_ID_PATTERN) @Size(max = CONTACT_ID_MAX_LENGTH)
            String contactId) {
        contactApplicationService.deleteContact(contactId);
    }
}
