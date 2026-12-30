package buralek.site.backend.transmissions.infrastructure.mail.adapter;

import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.port.TransmissionSender;
import org.springframework.stereotype.Component;

/**
 * Implements the domain's {@link TransmissionSender} port. Sends nothing yet.
 */
@Component
public class MailTransmissionSender implements TransmissionSender {

    @Override
    public void send(Transmission transmission) {
        // Sends nothing yet.
    }
}
