package buralek.site.backend.integration.github.domain.exception;

import buralek.site.backend.common.error.domain.exception.UpstreamUnavailableException;

/**
 * A GitHub call failed: an HTTP error, a timeout, a rate limit, a GraphQL
 * error, or an answer without the fields the call needs.
 *
 * <p>The message is for the log. It may name GitHub's own details, so it
 * never reaches an API client. The control panel catches it and shows its
 * GitHub readings as missing. Uncaught, as an
 * {@link UpstreamUnavailableException}, it answers {@code 502}.
 */
public class GithubUnavailableException extends UpstreamUnavailableException {

    public GithubUnavailableException(String message) {
        super(message);
    }

    public GithubUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
