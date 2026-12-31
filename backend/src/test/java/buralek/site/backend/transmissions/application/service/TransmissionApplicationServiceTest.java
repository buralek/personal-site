package buralek.site.backend.transmissions.application.service;

import buralek.site.backend.transmissions.application.dto.TransmissionRequest;
import buralek.site.backend.transmissions.application.dto.TransmissionRequestBuilder;
import buralek.site.backend.transmissions.application.mapper.TransmissionMapper;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import buralek.site.backend.transmissions.domain.service.TransmissionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransmissionApplicationServiceTest {

    @Mock
    private TransmissionService transmissionService;

    @Mock
    private TransmissionMapper transmissionMapper;

    @InjectMocks
    private TransmissionApplicationService transmissionApplicationService;

    @Test
    @DisplayName("WHEN calling send, THEN the mapped transmission goes to the domain service")
    void send1() {
        TransmissionRequest request = new TransmissionRequestBuilder()
                .replyTo("visitor@example.test")
                .subject("A question")
                .body("How far is the station?")
                .copyToSender(false)
                .build();
        Transmission transmission = new TransmissionBuilder()
                .replyTo("visitor@example.test")
                .subject("A question")
                .body("How far is the station?")
                .build();
        when(transmissionMapper.toTransmission(request)).thenReturn(transmission);

        transmissionApplicationService.send(request);

        verify(transmissionService).send(transmission);
    }
}
