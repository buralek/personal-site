package buralek.site.backend.transmissions.domain.service;

import buralek.site.backend.common.error.domain.exception.RateLimitExceededException;
import buralek.site.backend.common.error.domain.exception.RequestRefusedException;
import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionLimits;
import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.model.TransmissionRecordBuilder;
import buralek.site.backend.transmissions.domain.model.TransmissionStatus;
import buralek.site.backend.transmissions.domain.port.TransmissionRepository;
import buralek.site.backend.transmissions.domain.port.TransmissionSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Passes visitors' transmissions on to the station's owner, within the
 * {@link TransmissionLimits}.
 *
 * <p>A transmission over a limit leaves no record, so a script cannot fill the
 * storage. No log line names the visitor, the subject or the body.
 *
 * <p>The limit checks and the save are separate calls, so two transmissions at
 * the same moment can both pass as the last allowed one. One extra e-mail does
 * no harm.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransmissionService {

    private final TransmissionRepository transmissionRepository;
    private final TransmissionSender transmissionSender;
    private final SpamFilter spamFilter;
    private final TransmissionLimits transmissionLimits;
    private final Clock clock;

    /**
     * Sends the transmission and records what became of it.
     *
     * <p>Never make this method transactional: a transaction would hold a
     * database connection for as long as the mail server takes to answer.
     *
     * @throws RateLimitExceededException when the sender or the whole site sent
     *                                    too much within the window
     * @throws RequestRefusedException    when the sender is blocked, or the
     *                                    transmission is spam
     */
    public void send(Transmission transmission) {
        Instant now = clock.instant();
        checkLimits(transmission.replyTo(), now);

        UUID id = UUID.randomUUID();
        if (spamFilter.isSpam(transmission)) {
            transmissionRepository.save(toRecord(id, now, TransmissionStatus.SPAM, transmission));
            throw logAndBuildRefusal("the spam filter matched");
        }

        transmissionRepository.save(toRecord(id, now, TransmissionStatus.PENDING, transmission));
        try {
            transmissionSender.send(transmission);
        } catch (RuntimeException exception) {
            saveOutcome(toRecord(id, now, TransmissionStatus.FAILED, transmission));
            throw exception;
        }
        saveOutcome(toRecord(id, now, TransmissionStatus.SENT, transmission));
        log.info("Sent transmission [{}]", id);
    }

    private void checkLimits(String sender, Instant now) {
        if (transmissionRepository.countSenderTotalWithoutFailed(sender) >= transmissionLimits.senderTotal()) {
            throw logAndBuildRefusal("the sender reached the total limit");
        }
        Instant windowStart = now.minus(transmissionLimits.window());
        checkWindow("sender", transmissionRepository.findSenderArrivalTimesAfter(sender, windowStart),
                transmissionLimits.senderPerWindow(), now);
        checkWindow("site", transmissionRepository.findArrivalTimesAfter(windowStart),
                transmissionLimits.sitePerWindow(), now);
    }

    // The next transmission passes once fewer than `limit` arrivals are left in
    // the window. The arrivals come oldest first, so the one at size - limit is
    // the last that has to leave.
    private void checkWindow(String limitName, List<Instant> arrivalTimes, int limit, Instant now) {
        if (arrivalTimes.size() < limit) {
            return;
        }
        Instant lastToLeave = arrivalTimes.get(arrivalTimes.size() - limit);
        Duration retryAfter = Duration.between(now, lastToLeave.plus(transmissionLimits.window()));
        log.warn("Refused a transmission: the {} limit of [{}] per [{}] is reached",
                limitName, limit, transmissionLimits.window());
        throw new RateLimitExceededException("The " + limitName + " limit is reached", retryAfter);
    }

    private RequestRefusedException logAndBuildRefusal(String reason) {
        log.warn("Refused a transmission: {}", reason);
        return new RequestRefusedException("Transmission refused: " + reason);
    }

    // The delivery is over, so a failed save must not change the answer. After
    // a sent e-mail, an error would make the visitor send it again. After a
    // failed one, it would hide the real cause. The record stays PENDING.
    private void saveOutcome(TransmissionRecord outcome) {
        try {
            transmissionRepository.save(outcome);
        } catch (RuntimeException exception) {
            log.error("Could not record transmission [{}] as [{}]", outcome.id(), outcome.status(), exception);
        }
    }

    private TransmissionRecord toRecord(UUID id, Instant createdAt, TransmissionStatus status,
                                        Transmission transmission) {
        return new TransmissionRecordBuilder()
                .id(id)
                .createdAt(createdAt)
                .status(status)
                .replyTo(transmission.replyTo())
                .subject(transmission.subject())
                .build();
    }
}
