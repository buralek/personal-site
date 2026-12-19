package buralek.site.backend.integration.github.domain.exception;

/**
 * A GitHub call failed: an HTTP error, a timeout, a rate limit, a GraphQL
 * error, or an answer without the fields the call needs.
 *
 * <p>The message is for the log. It may name GitHub's own details, so it
 * never reaches an API client.
 */
public class GithubUnavailableException extends RuntimeException {

    public GithubUnavailableException(String message) {
        super(message);
    }

    public GithubUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
