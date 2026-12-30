package buralek.site.backend.common.error.domain.exception;

/**
 * An external system the API depends on failed: an HTTP error, a timeout, a
 * rate limit, or an answer the API cannot read.
 *
 * <p>Each integration throws its own subclass. The API's error handler maps
 * this type to {@code 502}, so it never imports an integration.
 *
 * <p>The message is for the log. It may name the external system's details,
 * so the response never echoes it.
 */
public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException(String message) {
        super(message);
    }

    public UpstreamUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
