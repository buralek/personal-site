package buralek.site.backend.hobbies.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.hobbies.application.dto.HobbiesResponse;
import buralek.site.backend.hobbies.application.dto.HobbyRequest;
import buralek.site.backend.hobbies.application.dto.HobbyResponse;
import buralek.site.backend.hobbies.application.dto.SavedHobbyResult;
import buralek.site.backend.hobbies.application.service.HobbyApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * Serves {@code /hobbies}, at the root of the API host: no {@code /api}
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
@Tag(name = "Hobbies", description = "The owner's hobbies, charted as constellations.")
public class HobbiesController {

    private static final String HOBBY_ID_PATTERN = "^[a-z][a-z0-9-]*$";
    private static final int HOBBY_ID_MAX_LENGTH = 64;
    private static final String HOBBY_ID_DESCRIPTION =
            "Stable key, such as board-games. Any valid id is accepted; a client draws an id it does not"
                    + " know over an empty sky.";

    private final HobbyApplicationService hobbyApplicationService;

    @GetMapping(path = "/hobbies", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List every hobby", description = "Serves every hobby, sorted by sort_order, then id.")
    public HobbiesResponse getHobbies() {
        return hobbyApplicationService.getHobbies();
    }

    @GetMapping(path = "/hobbies/{hobby-id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read one hobby", description = "Answers 404 when no hobby has the id.")
    public HobbyResponse getHobby(
            @Parameter(description = HOBBY_ID_DESCRIPTION)
            @PathVariable("hobby-id")
            @Pattern(regexp = HOBBY_ID_PATTERN) @Size(max = HOBBY_ID_MAX_LENGTH)
            String hobbyId) {
        return hobbyApplicationService.getHobby(hobbyId);
    }

    @PutMapping(path = "/hobbies/{hobby-id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Create or replace one hobby",
            description = "Answers 201 with a Location header when the id was new, 200 when it replaced a hobby.")
    public ResponseEntity<HobbyResponse> putHobby(
            @Parameter(description = HOBBY_ID_DESCRIPTION)
            @PathVariable("hobby-id")
            @Pattern(regexp = HOBBY_ID_PATTERN) @Size(max = HOBBY_ID_MAX_LENGTH)
            String hobbyId,
            @Valid @RequestBody HobbyRequest request) {
        SavedHobbyResult result = hobbyApplicationService.putHobby(hobbyId, request);
        if (result.created()) {
            return ResponseEntity
                    .created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                    .body(result.hobby());
        }
        return ResponseEntity.ok(result.hobby());
    }

    @DeleteMapping("/hobbies/{hobby-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Delete one hobby", description = "Always answers 204, also when no hobby had the id.")
    public void deleteHobby(
            @Parameter(description = HOBBY_ID_DESCRIPTION)
            @PathVariable("hobby-id")
            @Pattern(regexp = HOBBY_ID_PATTERN) @Size(max = HOBBY_ID_MAX_LENGTH)
            String hobbyId) {
        hobbyApplicationService.deleteHobby(hobbyId);
    }
}
