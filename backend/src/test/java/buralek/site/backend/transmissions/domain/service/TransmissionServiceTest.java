package buralek.site.backend.transmissions.domain.service;

import buralek.site.backend.common.error.domain.exception.RateLimitExceededException;
import buralek.site.backend.common.error.domain.exception.RequestRefusedException;
import buralek.site.backend.transmissions.domain.exception.TransmissionNotDeliveredException;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import buralek.site.backend.transmissions.domain.model.TransmissionLimits;
import buralek.site.backend.transmissions.domain.model.TransmissionLimitsBuilder;
import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.domain.port.TransmissionRepository;
import buralek.site.backend.transmissions.domain.port.TransmissionSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// An unstubbed repository mock reports no earlier transmissions, and an
// unstubbed spam filter matches nothing. So a test stubs only what it is about.
@ExtendWith(MockitoExtension.class)
class TransmissionServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-30T12:00:00Z");
    private static final Instant WINDOW_START = Instant.parse("2026-12-30T11:00:00Z");
    private static final String SENDER = "visitor@example.test";

    // Three different numbers, so a test cannot pass on the wrong limit.
    private static final TransmissionLimits LIMITS = new TransmissionLimitsBuilder()
            .senderPerWindow(5)
            .senderTotal(20)
            .sitePerWindow(30)
            .window(Duration.ofHours(1))
            .build();

    private static final Transmission TRANSMISSION = new TransmissionBuilder()
            .replyTo(SENDER)
            .subject("A question")
            .body("How far is the station?")
            .build();

    @Mock
    private TransmissionRepository transmissionRepository;

    @Mock
    private TransmissionSender transmissionSender;

    @Mock
    private SpamFilter spamFilter;

    private TransmissionService transmissionService;

    @BeforeEach
    void setUp() {
        transmissionService = new TransmissionService(transmissionRepository, transmissionSender, spamFilter,
                LIMITS, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("WHEN a transmission is allowed, THEN one record is saved as PENDING, the e-mail leaves, and the record becomes SENT")
    void send1() {
        transmissionService.send(TRANSMISSION);

        ArgumentCaptor<TransmissionRecord> saved = ArgumentCaptor.forClass(TransmissionRecord.class);
        InOrder order = inOrder(transmissionRepository, transmissionSender);
        order.verify(transmissionRepository).save(saved.capture());
        order.verify(transmissionSender).send(TRANSMISSION);
        order.verify(transmissionRepository).save(saved.capture());

        TransmissionRecord pending = saved.getAllValues().getFirst();
        TransmissionRecord sent = saved.getAllValues().getLast();
        assertThat(pending.status()).isEqualTo(TransmissionStatus.PENDING);
        assertThat(pending.createdAt()).isEqualTo(NOW);
        assertThat(pending.replyTo()).isEqualTo(SENDER);
        assertThat(pending.subject()).isEqualTo("A question");
        assertThat(sent.status()).isEqualTo(TransmissionStatus.SENT);
        assertThat(sent).usingRecursiveComparison().ignoringFields("status").isEqualTo(pending);
    }

    @Test
    @DisplayName("WHEN every limit has room for exactly one more, THEN the transmission is sent")
    void send2() {
        when(transmissionRepository.countSenderTotalWithoutFailed(SENDER)).thenReturn(19L);
        when(transmissionRepository.findSenderArrivalTimesAfter(SENDER, WINDOW_START)).thenReturn(arrivals(4));
        when(transmissionRepository.findArrivalTimesAfter(WINDOW_START)).thenReturn(arrivals(29));

        transmissionService.send(TRANSMISSION);

        verify(transmissionSender).send(TRANSMISSION);
    }

    @Test
    @DisplayName("WHEN the sender reached the window limit, THEN it is refused until the oldest arrival leaves the window")
    void send3() {
        when(transmissionRepository.findSenderArrivalTimesAfter(SENDER, WINDOW_START)).thenReturn(arrivals(5));

        RateLimitExceededException exception =
                assertThrows(RateLimitExceededException.class, () -> transmissionService.send(TRANSMISSION));

        // The oldest arrived at 11:01, so it leaves at 12:01.
        assertThat(exception.getRetryAfter()).isEqualTo(Duration.ofMinutes(1));
        verifyNothingSavedOrSent();
    }

    @Test
    @DisplayName("WHEN more arrivals than the limit are in the window, THEN the wait lasts until enough of them left")
    void send4() {
        when(transmissionRepository.findSenderArrivalTimesAfter(SENDER, WINDOW_START)).thenReturn(arrivals(7));

        RateLimitExceededException exception =
                assertThrows(RateLimitExceededException.class, () -> transmissionService.send(TRANSMISSION));

        // Three must leave before four are left. The third arrived at 11:03.
        assertThat(exception.getRetryAfter()).isEqualTo(Duration.ofMinutes(3));
    }

    @Test
    @DisplayName("WHEN the whole site reached its window limit, THEN a new sender is refused too")
    void send5() {
        when(transmissionRepository.findArrivalTimesAfter(WINDOW_START)).thenReturn(arrivals(30));

        RateLimitExceededException exception =
                assertThrows(RateLimitExceededException.class, () -> transmissionService.send(TRANSMISSION));

        assertThat(exception.getRetryAfter()).isEqualTo(Duration.ofMinutes(1));
        verifyNothingSavedOrSent();
    }

    @Test
    @DisplayName("WHEN the sender reached the total limit, THEN the sender is blocked and nothing is saved or sent")
    void send6() {
        when(transmissionRepository.countSenderTotalWithoutFailed(SENDER)).thenReturn(20L);

        assertThrows(RequestRefusedException.class, () -> transmissionService.send(TRANSMISSION));

        verifyNothingSavedOrSent();
    }

    @Test
    @DisplayName("WHEN the spam filter matches, THEN one SPAM record is saved and no e-mail leaves")
    void send7() {
        when(spamFilter.isSpam(TRANSMISSION)).thenReturn(true);

        assertThrows(RequestRefusedException.class, () -> transmissionService.send(TRANSMISSION));

        ArgumentCaptor<TransmissionRecord> saved = ArgumentCaptor.forClass(TransmissionRecord.class);
        verify(transmissionRepository).save(saved.capture());
        assertThat(saved.getValue().status()).isEqualTo(TransmissionStatus.SPAM);
        verifyNoInteractions(transmissionSender);
    }

    @Test
    @DisplayName("WHEN the delivery fails, THEN the record becomes FAILED and the exception passes through")
    void send8() {
        TransmissionNotDeliveredException failure = buildDeliveryFailure();
        doThrow(failure).when(transmissionSender).send(TRANSMISSION);

        TransmissionNotDeliveredException exception =
                assertThrows(TransmissionNotDeliveredException.class, () -> transmissionService.send(TRANSMISSION));

        assertThat(exception).isSameAs(failure);
        ArgumentCaptor<TransmissionRecord> saved = ArgumentCaptor.forClass(TransmissionRecord.class);
        verify(transmissionRepository, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(TransmissionRecord::status)
                .containsExactly(TransmissionStatus.PENDING, TransmissionStatus.FAILED);
        assertThat(saved.getAllValues()).extracting(TransmissionRecord::id).containsOnly(saved.getValue().id());
    }

    @Test
    @DisplayName("WHEN the e-mail left but its outcome cannot be saved, THEN the call still succeeds")
    void send9() {
        failSavesWithStatus(TransmissionStatus.SENT);

        assertDoesNotThrow(() -> transmissionService.send(TRANSMISSION));

        verify(transmissionSender).send(TRANSMISSION);
    }

    @Test
    @DisplayName("WHEN both the delivery and the save of its outcome fail, THEN the delivery's exception passes through")
    void send10() {
        TransmissionNotDeliveredException failure = buildDeliveryFailure();
        doThrow(failure).when(transmissionSender).send(TRANSMISSION);
        failSavesWithStatus(TransmissionStatus.FAILED);

        TransmissionNotDeliveredException exception =
                assertThrows(TransmissionNotDeliveredException.class, () -> transmissionService.send(TRANSMISSION));

        assertThat(exception).isSameAs(failure);
    }

    @Test
    @DisplayName("WHEN the first save fails, THEN no e-mail leaves")
    void send11() {
        doThrow(new IllegalStateException("database down")).when(transmissionRepository).save(any());

        assertThrows(IllegalStateException.class, () -> transmissionService.send(TRANSMISSION));

        verifyNoInteractions(transmissionSender);
    }

    private void verifyNothingSavedOrSent() {
        verify(transmissionRepository, never()).save(any());
        verifyNoInteractions(transmissionSender);
    }

    // Lenient, because the PENDING save does not match this stub's argument.
    private void failSavesWithStatus(TransmissionStatus status) {
        lenient().doThrow(new IllegalStateException("database down"))
                .when(transmissionRepository).save(argThat(saved -> saved != null && saved.status() == status));
    }

    private static TransmissionNotDeliveredException buildDeliveryFailure() {
        return new TransmissionNotDeliveredException("mail server down", new IllegalStateException("timeout"));
    }

    /** One arrival per minute, oldest first, from one minute after the window's start. */
    private static List<Instant> arrivals(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(minute -> WINDOW_START.plus(Duration.ofMinutes(minute)))
                .toList();
    }
}
