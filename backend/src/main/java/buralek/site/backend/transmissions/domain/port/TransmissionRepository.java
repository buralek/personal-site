package buralek.site.backend.transmissions.domain.port;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;

import java.time.Instant;
import java.util.List;

/**
 * Where the domain keeps its transmission records. Infrastructure implements
 * it.
 *
 * <p>A sender is an e-mail address, compared without regard to case.
 */
public interface TransmissionRepository {

    /**
     * When each transmission after {@code since} arrived, whatever its status,
     * oldest first.
     */
    List<Instant> findArrivalTimesAfter(Instant since);

    /** The same as {@link #findArrivalTimesAfter}, for one sender. */
    List<Instant> findSenderArrivalTimesAfter(String replyTo, Instant since);

    /**
     * How many transmissions the sender ever sent, without the {@code FAILED}
     * ones.
     */
    long countSenderTotalWithoutFailed(String replyTo);

    /** Stores the record under its id, creating or replacing it. */
    void save(TransmissionRecord transmissionRecord);
}
