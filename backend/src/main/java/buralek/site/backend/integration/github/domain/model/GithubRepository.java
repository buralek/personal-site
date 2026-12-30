package buralek.site.backend.integration.github.domain.model;

import org.immutables.value.Value;

/**
 * The GitHub repository the integration reads, and the branch it follows.
 *
 * <p>Build instances with {@code new GithubRepositoryBuilder()}.
 *
 * @param owner  the GitHub user that owns it
 * @param name   its name, such as {@code personal-site}
 * @param branch the branch whose builds the integration reads
 */
@Value.Builder
public record GithubRepository(String owner, String name, String branch) {
}
