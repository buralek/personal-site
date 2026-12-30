package buralek.site.backend.controlpanels.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.controlpanels.application.dto.AvailabilityRequest;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.StackRequest;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.application.service.ControlPanelApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves {@code /control-panels}, at the root of the API host: no
 * {@code /api} prefix and no version segment.
 *
 * <p>The station has one control panel, served as a singleton. Its two
 * writable parts, availability and stack, are sub-resources: each answers
 * {@code GET}, and a {@code PUT} replaces it whole. The other two parts are
 * read live from GitHub and have no route of their own.
 *
 * <p>Reads are public. The {@code PUT}s need the owner's bearer token, which
 * {@link SecurityConfig} enforces before a request gets here. A part always
 * exists, so a {@code PUT} always answers {@code 200}, never {@code 201}.
 *
 * <p>No class-level {@code @Validated}: it would switch off Spring MVC's own
 * parameter validation.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Control panels", description = "The station's control panel: availability, live build state,"
        + " commit activity and the stack.")
public class ControlPanelsController {

    private final ControlPanelApplicationService controlPanelApplicationService;

    @GetMapping(path = "/control-panels", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read the control panel",
            description = "Serves all four instruments. Station state and commit activity are read from GitHub,"
                    + " reused for a few minutes. When GitHub cannot be read, both are null"
                    + " and the stored instruments still show.")
    public ControlPanelsResponse getPanel() {
        return controlPanelApplicationService.getPanel();
    }

    @GetMapping(path = "/control-panels/availability", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read the availability", description = "Never calls GitHub.")
    public AvailabilityResponse getAvailability() {
        return controlPanelApplicationService.getAvailability();
    }

    @PutMapping(path = "/control-panels/availability",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Replace the availability", description = "Answers 200 with the stored availability.")
    public AvailabilityResponse putAvailability(@Valid @RequestBody AvailabilityRequest request) {
        return controlPanelApplicationService.putAvailability(request);
    }

    @GetMapping(path = "/control-panels/stack", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read the stack", description = "Serves every channel in display order. Never calls GitHub.")
    public StackResponse getStack() {
        return controlPanelApplicationService.getStack();
    }

    @PutMapping(path = "/control-panels/stack",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Replace the stack",
            description = "Replaces every channel; the list order becomes the display order."
                    + " Answers 200 with the stored stack.")
    public StackResponse putStack(@Valid @RequestBody StackRequest request) {
        return controlPanelApplicationService.putStack(request);
    }
}
