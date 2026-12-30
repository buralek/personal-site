package buralek.site.backend.integration.github.domain.port;

import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.ContributionDay;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What the integration can read from GitHub, for the configured GitHub
 * repository. Other modules depend on this port and the integration's domain
 * models only; infrastructure implements it.
 *
 * <p>Every read throws {@link GithubUnavailableException} when GitHub fails.
 */
public interface GithubGateway {

    /** The GitHub repository and branch every other read is about. Never calls GitHub. */
    GithubRepository repository();

    /** The CI workflow's most recent runs on the branch, newest first. */
    List<WorkflowRun> recentWorkflowRuns();

    /**
     * The test report's summary on a commit, as the CI workflow wrote it.
     * Empty when the commit has no test report.
     */
    Optional<String> testReportSummary(String commitSha);

    /** The owner's contributions from {@code from} to {@code to}, one entry per day, oldest first. */
    List<ContributionDay> contributionCalendar(Instant from, Instant to);

    /** Every commit since {@code since}, on any branch, each id once. */
    Set<String> commitsSince(Instant since);
}
