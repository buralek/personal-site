package buralek.site.backend.transmissions.infrastructure.persistent.adapter;

import buralek.site.backend.transmissions.domain.model.TransmissionRecord;
import buralek.site.backend.transmissions.domain.port.TransmissionRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Implements the domain's {@link TransmissionRepository} port. Stores nothing
 * yet, so it reports no transmissions.
 */
@Component
public class TransmissionPersistentRepository implements TransmissionRepository {

    @Override
    public List<Instant> findArrivalTimesAfter(Instant since) {
        return List.of();
    }

    @Override
    public List<Instant> findSenderArrivalTimesAfter(String replyTo, Instant since) {
        return List.of();
    }

    @Override
    public long countSenderTotalWithoutFailed(String replyTo) {
        return 0;
    }

    @Override
    public void save(TransmissionRecord transmissionRecord) {
        // Stores nothing yet.
    }
}
