package buralek.site.backend.common.error.domain.exception;

import java.time.Duration;

/**
 * The caller reached a limit that frees up again with time.
 *
 * <p>Every feature throws this one type for such a limit. It lives in
 * {@code common} so the API's error handler never imports a feature.
 *
 * <p>The message names the limit and is for the log only.
 */
public class RateLimitExceededException extends RuntimeException {

    /** How long until the same request can pass. */
    private final Duration retryAfter;

    public RateLimitExceededException(String message, Duration retryAfter) {
        super(message);
        this.retryAfter = retryAfter;
    }

    public Duration getRetryAfter() {
        return retryAfter;
    }
}
