package buralek.site.backend.integration.github.infrastructure.client;

import buralek.site.backend.integration.github.application.properties.GithubProperties;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.ContributionDay;
import buralek.site.backend.integration.github.domain.model.ContributionDayBuilder;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.GithubRepositoryBuilder;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.model.WorkflowRunBuilder;
import buralek.site.backend.integration.github.domain.port.GithubGateway;
import buralek.site.backend.integration.github.infrastructure.client.dto.BranchRef;
import buralek.site.backend.integration.github.infrastructure.client.dto.CombinedStatusResponse;
import buralek.site.backend.integration.github.infrastructure.client.dto.ContributionWeek;
import buralek.site.backend.integration.github.infrastructure.client.dto.WorkflowRunsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.graphql.ResponseError;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Implements the {@link GithubGateway} port with GitHub's REST and GraphQL
 * APIs, for the configured GitHub repository and owner.
 *
 * <p>REST answers bind to the records in {@code dto/}, in GitHub's
 * snake_case. GraphQL answers bind through Spring for GraphQL, in GitHub's
 * camelCase, after the client checks them for errors.
 *
 * <p>Every failure becomes a {@link GithubUnavailableException}: an HTTP
 * error, a timeout, a GraphQL error, or an answer missing a field.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClient implements GithubGateway {

    /** Enough recent runs that one of them has completed. */
    static final int RECENT_RUNS = 20;

    /** GraphQL's largest page. A full page means the answer may be cut short. */
    static final int GRAPHQL_PAGE = 100;

    static final String CONTRIBUTION_CALENDAR_QUERY = """
            query($login: String!, $from: DateTime!, $to: DateTime!) {
              user(login: $login) {
                contributionsCollection(from: $from, to: $to) {
                  contributionCalendar {
                    weeks { contributionDays { date contributionCount } }
                  }
                }
              }
            }""";

    static final String BRANCH_COMMITS_QUERY = """
            query($owner: String!, $name: String!, $since: GitTimestamp!) {
              repository(owner: $owner, name: $name) {
                refs(refPrefix: "refs/heads/", first: %d) {
                  nodes {
                    target {
                      ... on Commit {
                        history(since: $since, first: %d) { nodes { oid } }
                      }
                    }
                  }
                }
              }
            }""".formatted(GRAPHQL_PAGE, GRAPHQL_PAGE);

    private static final String CALENDAR_WEEKS = "user.contributionsCollection.contributionCalendar.weeks";
    private static final String BRANCHES = "repository.refs.nodes";

    private final RestClient githubRestClient;
    private final HttpSyncGraphQlClient githubGraphQlClient;
    private final GithubProperties githubProperties;

    @Override
    public GithubRepository repository() {
        return new GithubRepositoryBuilder()
                .owner(githubProperties.owner())
                .name(githubProperties.repository())
                .branch(githubProperties.branch())
                .build();
    }

    /** Reads the configured workflow's runs on the configured branch. */
    @Override
    public List<WorkflowRun> recentWorkflowRuns() {
        WorkflowRunsResponse response = call("the workflow runs", () -> githubRestClient.get()
                .uri("/repos/{owner}/{repository}/actions/workflows/{workflow}/runs?branch={branch}&per_page={size}",
                        githubProperties.owner(), githubProperties.repository(), githubProperties.workflow(),
                        githubProperties.branch(), RECENT_RUNS)
                .retrieve()
                .body(WorkflowRunsResponse.class));
        return required(response.workflowRuns(), "workflow_runs").stream()
                .map(run -> new WorkflowRunBuilder()
                        .status(required(run.status(), "status"))
                        .conclusion(run.conclusion())
                        .headSha(required(run.headSha(), "head_sha"))
                        .build())
                .toList();
    }

    /**
     * Reads the description of the configured test report commit status. The
     * combined status holds the latest status per context. Empty when the
     * commit has no such status, or it has no description.
     */
    @Override
    public Optional<String> testReportSummary(String commitSha) {
        CombinedStatusResponse response = call("the test report commit status", () -> githubRestClient.get()
                .uri("/repos/{owner}/{repository}/commits/{sha}/status?per_page=100",
                        githubProperties.owner(), githubProperties.repository(), commitSha)
                .retrieve()
                .body(CombinedStatusResponse.class));
        return required(response.statuses(), "statuses").stream()
                .filter(status -> githubProperties.testReportContext().equals(status.context()))
                .findFirst()
                .map(CombinedStatusResponse.CommitStatus::description);
    }

    @Override
    public List<ContributionDay> contributionCalendar(Instant from, Instant to) {
        List<ContributionWeek> weeks = graphql("the contribution calendar", CONTRIBUTION_CALENDAR_QUERY,
                Map.of("login", githubProperties.owner(), "from", from.toString(), "to", to.toString()),
                CALENDAR_WEEKS, ContributionWeek.class);
        List<ContributionDay> days = new ArrayList<>();
        for (ContributionWeek week : weeks) {
            for (ContributionWeek.Day day : required(week.contributionDays(), "contributionDays")) {
                days.add(new ContributionDayBuilder()
                        .date(required(day.date(), "date"))
                        .count(day.contributionCount())
                        .build());
            }
        }
        return days;
    }

    /** A commit on two branches is one id. */
    @Override
    public Set<String> commitsSince(Instant since) {
        List<BranchRef> branches = graphql("the commits on every branch", BRANCH_COMMITS_QUERY,
                Map.of("owner", githubProperties.owner(), "name", githubProperties.repository(),
                        "since", since.toString()),
                BRANCHES, BranchRef.class);
        if (branches.size() >= GRAPHQL_PAGE) {
            log.warn("GitHub listed [{}] branches, a full page: commits on later branches are not counted",
                    branches.size());
        }
        Set<String> commitIds = new LinkedHashSet<>();
        for (BranchRef branch : branches) {
            List<BranchRef.Commit> commits = commitsOn(branch);
            if (commits.size() >= GRAPHQL_PAGE) {
                log.warn("A branch has [{}] commits since [{}], a full page: older ones are not counted",
                        commits.size(), since);
            }
            for (BranchRef.Commit commit : commits) {
                commitIds.add(required(commit.oid(), "oid"));
            }
        }
        return commitIds;
    }

    /** A branch whose tip is not a commit carries no history: it has none. */
    private static List<BranchRef.Commit> commitsOn(BranchRef branch) {
        if (branch.target() == null || branch.target().history() == null
                || branch.target().history().nodes() == null) {
            return List.of();
        }
        return branch.target().history().nodes();
    }

    /**
     * Sends one GraphQL query and binds the list at {@code path}.
     *
     * <p>GraphQL answers {@code 200} even when a query fails, so the answer
     * is checked here: any entry in {@code errors} fails the call, and so
     * does a {@code null} anywhere along the path, such as an unknown owner.
     * Spring's {@code retrieveSync} would return an empty list for both.
     */
    private <T> List<T> graphql(String what, String query, Map<String, Object> variables, String path,
                                Class<T> type) {
        ClientGraphQlResponse response = call(what, () -> githubGraphQlClient
                .document(query)
                .variables(variables)
                .executeSync());
        List<ResponseError> errors = response.getErrors();
        if (!errors.isEmpty()) {
            throw new GithubUnavailableException("GitHub GraphQL failed for " + what + ": "
                    + errors.getFirst().getMessage());
        }
        ClientResponseField field = response.field(path);
        if (field.getValue() == null) {
            throw new GithubUnavailableException("GitHub's answer has no [" + path + "] for " + what);
        }
        return call(what, () -> field.toEntityList(type));
    }

    /** Runs one call and turns every failure into a {@link GithubUnavailableException}. */
    private <T> T call(String what, Supplier<@Nullable T> request) {
        T body;
        try {
            body = request.get();
        } catch (RestClientException | GraphQlClientException | HttpMessageConversionException e) {
            throw new GithubUnavailableException("GitHub call failed for " + what, e);
        }
        if (body == null) {
            throw new GithubUnavailableException("GitHub sent no body for " + what);
        }
        return body;
    }

    private static <T> T required(@Nullable T value, String field) {
        if (value == null) {
            throw new GithubUnavailableException("GitHub's answer has no [" + field + "]");
        }
        return value;
    }
}
