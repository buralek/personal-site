package buralek.site.backend.transmissions.domain.port;

import buralek.site.backend.transmissions.domain.exception.TransmissionNotDeliveredException;
import buralek.site.backend.transmissions.domain.model.Transmission;

/**
 * Delivers transmissions to the station's owner. Infrastructure implements it.
 */
public interface TransmissionSender {

    /**
     * Returns once the transmission is on its way.
     *
     * @throws TransmissionNotDeliveredException when it could not be handed over
     */
    void send(Transmission transmission);
}
