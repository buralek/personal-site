package buralek.site.backend.controlpanels.domain.port;

import buralek.site.backend.controlpanels.domain.model.Availability;

/**
 * Where the domain reads and writes the availability reading.
 * Infrastructure implements it.
 */
public interface AvailabilityRepository {

    /**
     * The stored reading.
     *
     * @throws IllegalStateException when no reading is stored: the panel's
     *                               row is missing, which is a server fault
     */
    Availability find();

    /**
     * Stores the reading, whether or not one was stored before.
     *
     * @return the reading as stored
     */
    Availability save(Availability availability);
}
