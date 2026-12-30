package buralek.site.backend.transmissions.application.service;

import buralek.site.backend.transmissions.application.dto.TransmissionRequest;
import buralek.site.backend.transmissions.application.mapper.TransmissionMapper;
import buralek.site.backend.transmissions.domain.service.TransmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The transmission use case: translates the request and hands it to the domain.
 */
@Service
@RequiredArgsConstructor
public class TransmissionApplicationService {

    private final TransmissionService transmissionService;
    private final TransmissionMapper transmissionMapper;

    public void send(TransmissionRequest request) {
        transmissionService.send(transmissionMapper.toTransmission(request));
    }
}
