package buralek.site.backend.transmissions.application.mapper;

import buralek.site.backend.transmissions.application.dto.TransmissionRequest;
import buralek.site.backend.transmissions.application.dto.TransmissionRequestBuilder;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TransmissionMapperTest {

    private final TransmissionMapper transmissionMapper = new TransmissionMapper();

    @Test
    @DisplayName("WHEN calling toTransmission, THEN the address, the subject and the body reach the domain unchanged")
    void toTransmission1() {
        TransmissionRequest request = new TransmissionRequestBuilder()
                .replyTo("visitor@example.test")
                .subject("A question")
                .body("First line.\nSecond line.")
                .copyToSender(true)
                .build();

        Transmission result = transmissionMapper.toTransmission(request);

        assertThat(result).isEqualTo(new TransmissionBuilder()
                .replyTo("visitor@example.test")
                .subject("A question")
                .body("First line.\nSecond line.")
                .build());
    }
}
