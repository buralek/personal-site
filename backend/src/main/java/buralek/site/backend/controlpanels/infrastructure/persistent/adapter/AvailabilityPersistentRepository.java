package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.port.AvailabilityRepository;
import org.springframework.stereotype.Component;

/**
 * Implements the domain's {@link AvailabilityRepository} port.
 *
 * <p>Stores nothing yet: no control panel table exists, so a read fails and a
 * write is dropped.
 */
@Component
public class AvailabilityPersistentRepository implements AvailabilityRepository {

    @Override
    public Availability find() {
        throw new UnsupportedOperationException("Availability is not stored yet");
    }

    @Override
    public Availability save(Availability availability) {
        return availability;
    }
}
