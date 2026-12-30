package buralek.site.backend.transmissions.application.mapper;

import buralek.site.backend.transmissions.application.dto.TransmissionRequest;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import org.springframework.stereotype.Service;

/**
 * Maps a request to the domain model. One direction only: the response has no
 * body.
 */
@Service
public class TransmissionMapper {

    /** Drops {@code copyToSender}: the station sends no copy. */
    public Transmission toTransmission(TransmissionRequest request) {
        return new TransmissionBuilder()
                .replyTo(request.replyTo())
                .subject(request.subject())
                .body(request.body())
                .build();
    }
}
