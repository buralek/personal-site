package buralek.site.backend.transmissions.infrastructure.mail.adapter;

import buralek.site.backend.transmissions.application.properties.TransmissionsProperties;
import buralek.site.backend.transmissions.domain.exception.TransmissionNotDeliveredException;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

// The mail sender is a mock, so no test ever reaches a mail server.
@ExtendWith(MockitoExtension.class)
class MailTransmissionSenderTest {

    private static final TransmissionsProperties PROPERTIES = new TransmissionsProperties(
            "station@example.test", "owner@example.test", Duration.ofHours(1), 5, 20, 20);

    private static final Transmission TRANSMISSION = new TransmissionBuilder()
            .replyTo("visitor@example.test")
            .subject("A question")
            .body("How far is the station?")
            .build();

    @Mock
    private JavaMailSender javaMailSender;

    private MailTransmissionSender mailTransmissionSender;

    @BeforeEach
    void setUp() {
        mailTransmissionSender = new MailTransmissionSender(javaMailSender, PROPERTIES);
    }

    @Test
    @DisplayName("WHEN sending, THEN the site writes to the owner and a reply goes to the visitor")
    void send1() {
        mailTransmissionSender.send(TRANSMISSION);

        SimpleMailMessage message = captureMessage();
        assertThat(message.getFrom()).isEqualTo("station@example.test");
        assertThat(message.getTo()).containsExactly("owner@example.test");
        assertThat(message.getReplyTo()).isEqualTo("visitor@example.test");
        assertThat(message.getCc()).isNull();
        assertThat(message.getBcc()).isNull();
    }

    @Test
    @DisplayName("WHEN sending, THEN the subject carries the site's prefix and the text names the visitor before the body")
    void send2() {
        mailTransmissionSender.send(TRANSMISSION);

        SimpleMailMessage message = captureMessage();
        assertThat(message.getSubject()).isEqualTo("[buralek.com] A question");
        assertThat(message.getText()).isEqualTo("From: visitor@example.test\n\nHow far is the station?");
    }

    @Test
    @DisplayName("WHEN the mail server fails, THEN TransmissionNotDeliveredException carries the cause")
    void send3() {
        MailSendException failure = new MailSendException("connection refused");
        doThrow(failure).when(javaMailSender).send(any(SimpleMailMessage.class));

        TransmissionNotDeliveredException exception = assertThrows(TransmissionNotDeliveredException.class,
                () -> mailTransmissionSender.send(TRANSMISSION));

        assertThat(exception).hasCause(failure);
    }

    private SimpleMailMessage captureMessage() {
        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(message.capture());
        return message.getValue();
    }
}
