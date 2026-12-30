package buralek.site.backend.common.error.domain.exception;

/**
 * The API understood a valid request and will not carry it out. Waiting does
 * not help, unlike with {@link RateLimitExceededException}.
 *
 * <p>The message says why and is for the log only. The caller must not learn
 * the reason: it would tell a spammer which rule to avoid.
 */
public class RequestRefusedException extends RuntimeException {

    public RequestRefusedException(String message) {
        super(message);
    }
}
