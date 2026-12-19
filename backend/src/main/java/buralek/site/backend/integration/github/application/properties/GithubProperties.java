package buralek.site.backend.integration.github.application.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.ZoneId;

/**
 * Which GitHub repository the station reads, and how.
 *
 * <p>Every value is required, so a missing one fails startup. An environment
 * variable overrides each one through relaxed binding, such as
 * {@code SITE_GITHUB_BRANCH}.
 *
 * @param baseUrl         the GitHub API's root, such as
 *                        {@code https://api.github.com}
 * @param apiVersion      the REST API version every call asks for, so a new
 *                        GitHub default cannot change the answers
 * @param connectTimeout  how long a call waits to connect to GitHub
 * @param readTimeout     how long a call waits for GitHub's answer; a
 *                        reader waits on it, so keep it short
 * @param owner           the GitHub user that owns the repository; also whose
 *                        contribution calendar the heatmap shows, so it must
 *                        be a user, not an organisation
 * @param repository      the GitHub repository's name
 * @param branch          the branch whose builds give the status
 * @param workflow        the CI workflow file whose runs give the status and
 *                        the test counts
 * @param testReportCheck the check run that workflow writes the test counts into
 * @param timeZone        where "this week" starts: Monday 00:00 in this zone
 * @param cacheTtl        how long one GitHub answer is reused
 * @param token           the token every call carries; a secret, supplied by
 *                        the environment
 */
@Validated
@ConfigurationProperties("site.github")
public record GithubProperties(
        @NotBlank String baseUrl,
        @NotBlank String apiVersion,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout,
        @NotBlank String owner,
        @NotBlank String repository,
        @NotBlank String branch,
        @NotBlank String workflow,
        @NotBlank String testReportCheck,
        @NotNull ZoneId timeZone,
        @NotNull Duration cacheTtl,
        @NotBlank String token) {

    /** Keeps the token out of logs and failure messages. */
    @Override
    public String toString() {
        return "GithubProperties[baseUrl=" + baseUrl
                + ", apiVersion=" + apiVersion
                + ", connectTimeout=" + connectTimeout
                + ", readTimeout=" + readTimeout
                + ", owner=" + owner
                + ", repository=" + repository
                + ", branch=" + branch
                + ", workflow=" + workflow
                + ", testReportCheck=" + testReportCheck
                + ", timeZone=" + timeZone
                + ", cacheTtl=" + cacheTtl
                + ", token=***]";
    }
}
