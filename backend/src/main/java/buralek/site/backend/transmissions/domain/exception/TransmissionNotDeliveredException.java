package buralek.site.backend.transmissions.domain.exception;

import buralek.site.backend.common.error.domain.exception.UpstreamUnavailableException;

/**
 * The mail server did not take a transmission.
 *
 * <p>The message is for the log. As an {@link UpstreamUnavailableException},
 * it answers {@code 502}.
 */
public class TransmissionNotDeliveredException extends UpstreamUnavailableException {

    public TransmissionNotDeliveredException(String message, Throwable cause) {
        super(message, cause);
    }
}
