package buralek.site.backend.transmissions.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.transmissions.application.dto.TransmissionRequest;
import buralek.site.backend.transmissions.application.service.TransmissionApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves {@code POST /transmissions}, at the root of the API host.
 *
 * <p>The one write that needs no token: visitors send it, and
 * {@link SecurityConfig} lists it as public. The domain's sending limits
 * protect the owner's inbox instead.
 *
 * <p>Answers {@code 202} without a body or a {@code Location}: a client cannot
 * read a transmission back.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Transmissions", description = "Messages from visitors to the station's owner.")
public class TransmissionsController {

    private final TransmissionApplicationService transmissionApplicationService;

    @PostMapping(path = "/transmissions", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Send a message to the owner",
            description = "Needs no token. Answers 202 once the mail server took the message."
                    + " Answers 429 with Retry-After when too many messages arrived within the last hour,"
                    + " 403 when the station does not accept the message,"
                    + " and 502 when the mail server fails.")
    public void postTransmission(@Valid @RequestBody TransmissionRequest request) {
        transmissionApplicationService.send(request);
    }
}
