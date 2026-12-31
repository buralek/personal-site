package buralek.site.backend.transmissions.infrastructure.mail.adapter;

import buralek.site.backend.transmissions.application.properties.TransmissionsProperties;
import buralek.site.backend.transmissions.domain.exception.TransmissionNotDeliveredException;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.port.TransmissionSender;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Implements the domain's {@link TransmissionSender} port with an e-mail to
 * the owner.
 *
 * <p>The visitor's address goes into {@code Reply-To}, never into
 * {@code From}: the owner answers with the mail client's reply button, and no
 * mail server would accept the site sending as the visitor.
 *
 * <p>Plain text only, so nothing a visitor types can render as markup.
 */
@Component
@RequiredArgsConstructor
public class MailTransmissionSender implements TransmissionSender {

    /** Lets the owner's mail client filter the site's messages. */
    static final String SUBJECT_PREFIX = "[buralek.com] ";

    private final JavaMailSender javaMailSender;
    private final TransmissionsProperties transmissionsProperties;

    @Override
    public void send(Transmission transmission) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(transmissionsProperties.from());
        message.setTo(transmissionsProperties.recipient());
        message.setReplyTo(transmission.replyTo());
        message.setSubject(SUBJECT_PREFIX + transmission.subject());
        message.setText("From: " + transmission.replyTo() + "\n\n" + transmission.body());
        try {
            javaMailSender.send(message);
        } catch (MailException exception) {
            throw new TransmissionNotDeliveredException("The mail server did not take the transmission", exception);
        }
    }
}
