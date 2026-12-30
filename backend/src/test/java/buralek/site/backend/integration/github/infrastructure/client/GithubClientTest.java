package buralek.site.backend.integration.github.infrastructure.client;

import buralek.site.backend.integration.github.application.config.GithubConfig;
import buralek.site.backend.integration.github.application.properties.GithubProperties;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.ContributionDay;
import buralek.site.backend.integration.github.domain.model.ContributionDayBuilder;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.GithubRepositoryBuilder;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.model.WorkflowRunBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

// The client talks to MockRestServiceServer, never to GitHub. GithubConfig
// builds both the RestClient and the GraphQL client on top of it, so the
// requests carry the configured base URL and headers, as in production.
class GithubClientTest {

    // A base URL and API version unlike production's, so the tests prove the
    // client takes both from configuration.
    private static final GithubProperties PROPERTIES = new GithubProperties("https://github.test",
            "2099-01-01", Duration.ofSeconds(3), Duration.ofSeconds(5), "buralek", "personal-site", "main",
            "build.yml", "test-counts", "test-github-token");

    private static final String RUNS_URL =
            "https://github.test/repos/buralek/personal-site/actions/workflows/build.yml/runs?branch=main&per_page=20";
    private static final String STATUS_URL =
            "https://github.test/repos/buralek/personal-site/commits/abc123/status?per_page=100";
    private static final String GRAPHQL_URL = "https://github.test/graphql";

    private MockRestServiceServer server;
    private GithubClient githubClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = GithubConfig.configure(builder, PROPERTIES).build();
        githubClient = new GithubClient(restClient, GithubConfig.graphQlClient(restClient, PROPERTIES), PROPERTIES);
    }

    @Test
    @DisplayName("WHEN calling repository, THEN the configured owner, name and branch return without a GitHub call")
    void repository1() {
        GithubRepository result = githubClient.repository();

        assertThat(result).isEqualTo(new GithubRepositoryBuilder()
                .owner("buralek").name("personal-site").branch("main").build());
        server.verify();
    }

    @Test
    @DisplayName("WHEN calling recentWorkflowRuns, THEN the configured workflow's runs on the branch are read with the token, newest first")
    void recentWorkflowRuns1() {
        server.expect(requestTo(RUNS_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-github-token"))
                .andExpect(header("X-GitHub-Api-Version", "2099-01-01"))
                .andRespond(withSuccess("""
                        {"total_count": 2, "workflow_runs": [
                          {"status": "in_progress", "conclusion": null, "head_sha": "new111"},
                          {"status": "completed", "conclusion": "success", "head_sha": "old222"}
                        ]}""", MediaType.APPLICATION_JSON));

        List<WorkflowRun> result = githubClient.recentWorkflowRuns();

        assertThat(result).containsExactly(
                new WorkflowRunBuilder().status("in_progress").conclusion(null).headSha("new111").build(),
                new WorkflowRunBuilder().status("completed").conclusion("success").headSha("old222").build());
        server.verify();
    }

    @Test
    @DisplayName("WHEN the workflow has no runs, THEN an empty list is returned")
    void recentWorkflowRuns2() {
        server.expect(requestTo(RUNS_URL))
                .andRespond(withSuccess("{\"total_count\": 0, \"workflow_runs\": []}", MediaType.APPLICATION_JSON));

        List<WorkflowRun> result = githubClient.recentWorkflowRuns();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN GitHub answers 401, THEN GithubUnavailableException is thrown")
    void recentWorkflowRuns3() {
        server.expect(requestTo(RUNS_URL)).andRespond(withUnauthorizedRequest());

        assertThrows(GithubUnavailableException.class, () -> githubClient.recentWorkflowRuns());
    }

    @Test
    @DisplayName("WHEN GitHub answers 500, THEN GithubUnavailableException is thrown")
    void recentWorkflowRuns4() {
        server.expect(requestTo(RUNS_URL)).andRespond(withServerError());

        assertThrows(GithubUnavailableException.class, () -> githubClient.recentWorkflowRuns());
    }

    @Test
    @DisplayName("WHEN GitHub times out, THEN GithubUnavailableException is thrown with the timeout as its cause")
    void recentWorkflowRuns5() {
        server.expect(requestTo(RUNS_URL)).andRespond(withException(new SocketTimeoutException("Read timed out")));

        GithubUnavailableException thrown = assertThrows(GithubUnavailableException.class,
                () -> githubClient.recentWorkflowRuns());

        assertThat(thrown).hasRootCauseInstanceOf(SocketTimeoutException.class);
    }

    @Test
    @DisplayName("WHEN GitHub's answer has no workflow_runs, THEN GithubUnavailableException is thrown")
    void recentWorkflowRuns6() {
        server.expect(requestTo(RUNS_URL)).andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThrows(GithubUnavailableException.class, () -> githubClient.recentWorkflowRuns());
    }

    @Test
    @DisplayName("WHEN the commit has the test report status among others, THEN its description is returned as written")
    void testReportSummary1() {
        server.expect(requestTo(STATUS_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-github-token"))
                .andRespond(withSuccess("""
                        {"state": "success", "total_count": 2, "statuses": [
                          {"context": "ci/lint", "description": "lint passed"},
                          {"context": "test-counts",
                           "description": "{\\"tests_passing\\": 382, \\"tests_total\\": 384}"}
                        ]}""", MediaType.APPLICATION_JSON));

        Optional<String> result = githubClient.testReportSummary("abc123");

        assertThat(result).contains("{\"tests_passing\": 382, \"tests_total\": 384}");
        server.verify();
    }

    @Test
    @DisplayName("WHEN the commit has no test report status, THEN the summary is empty")
    void testReportSummary2() {
        server.expect(requestTo(STATUS_URL))
                .andRespond(withSuccess("""
                        {"state": "success", "total_count": 1, "statuses": [
                          {"context": "ci/lint", "description": "lint passed"}
                        ]}""", MediaType.APPLICATION_JSON));

        Optional<String> result = githubClient.testReportSummary("abc123");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN the test report status has no description, THEN the summary is empty")
    void testReportSummary3() {
        server.expect(requestTo(STATUS_URL))
                .andRespond(withSuccess("""
                        {"state": "success", "total_count": 1, "statuses": [
                          {"context": "test-counts", "description": null}
                        ]}""", MediaType.APPLICATION_JSON));

        Optional<String> result = githubClient.testReportSummary("abc123");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN GitHub refuses the token with 403, THEN GithubUnavailableException is raised")
    void testReportSummary4() {
        server.expect(requestTo(STATUS_URL)).andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThrows(GithubUnavailableException.class, () -> githubClient.testReportSummary("abc123"));
    }

    @Test
    @DisplayName("WHEN calling contributionCalendar, THEN one GraphQL POST carries the query, the owner's login and the range")
    void contributionCalendar1() {
        server.expect(requestTo(GRAPHQL_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-github-token"))
                .andExpect(jsonPath("$.query").value(GithubClient.CONTRIBUTION_CALENDAR_QUERY))
                .andExpect(jsonPath("$.variables.login").value("buralek"))
                .andExpect(jsonPath("$.variables.from").value("2026-09-20T00:00:00Z"))
                .andExpect(jsonPath("$.variables.to").value("2026-12-19T23:59:59Z"))
                .andRespond(withSuccess("""
                        {"data": {"user": {"contributionsCollection": {"contributionCalendar": {"weeks": [
                          {"contributionDays": [
                            {"date": "2026-09-20", "contributionCount": 0},
                            {"date": "2026-09-21", "contributionCount": 4}]},
                          {"contributionDays": [
                            {"date": "2026-09-22", "contributionCount": 7}]}
                        ]}}}}}""", MediaType.APPLICATION_JSON));

        List<ContributionDay> result = githubClient.contributionCalendar(
                Instant.parse("2026-09-20T00:00:00Z"), Instant.parse("2026-12-19T23:59:59Z"));

        assertThat(result).containsExactly(
                buildDay("2026-09-20", 0),
                buildDay("2026-09-21", 4),
                buildDay("2026-09-22", 7));
        server.verify();
    }

    @Test
    @DisplayName("WHEN GraphQL answers 200 with an errors array, THEN GithubUnavailableException is thrown")
    void contributionCalendar2() {
        server.expect(requestTo(GRAPHQL_URL))
                .andRespond(withSuccess("""
                        {"data": null, "errors": [{"message": "Something went wrong"}]}""",
                        MediaType.APPLICATION_JSON));

        GithubUnavailableException thrown = assertThrows(GithubUnavailableException.class,
                () -> githubClient.contributionCalendar(Instant.EPOCH, Instant.EPOCH));

        assertThat(thrown).hasMessageContaining("Something went wrong");
    }

    @Test
    @DisplayName("WHEN the owner is no GitHub user, THEN GithubUnavailableException is thrown")
    void contributionCalendar3() {
        server.expect(requestTo(GRAPHQL_URL))
                .andRespond(withSuccess("{\"data\": {\"user\": null}}", MediaType.APPLICATION_JSON));

        assertThrows(GithubUnavailableException.class,
                () -> githubClient.contributionCalendar(Instant.EPOCH, Instant.EPOCH));
    }

    @Test
    @DisplayName("WHEN calling commitsSince, THEN one GraphQL POST carries the GitHub repository and the start of the window")
    void commitsSince1() {
        server.expect(requestTo(GRAPHQL_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.query").value(GithubClient.BRANCH_COMMITS_QUERY))
                .andExpect(jsonPath("$.variables.owner").value("buralek"))
                .andExpect(jsonPath("$.variables.name").value("personal-site"))
                .andExpect(jsonPath("$.variables.since").value("2026-12-13T23:00:00Z"))
                .andRespond(withSuccess(branches("[]"), MediaType.APPLICATION_JSON));

        Set<String> result = githubClient.commitsSince(Instant.parse("2026-12-13T23:00:00Z"));

        assertThat(result).isEmpty();
        server.verify();
    }

    @Test
    @DisplayName("WHEN two branches share a commit, THEN that commit is one id in the result")
    void commitsSince2() {
        server.expect(requestTo(GRAPHQL_URL))
                .andRespond(withSuccess(branches("""
                        [
                          {"target": {"history": {"nodes": [{"oid": "shared1"}, {"oid": "main2"}]}}},
                          {"target": {"history": {"nodes": [{"oid": "shared1"}, {"oid": "feature3"}]}}}
                        ]"""), MediaType.APPLICATION_JSON));

        Set<String> result = githubClient.commitsSince(Instant.EPOCH);

        assertThat(result).containsExactlyInAnyOrder("shared1", "main2", "feature3");
    }

    @Test
    @DisplayName("WHEN a branch's tip is not a commit, THEN that branch is skipped")
    void commitsSince3() {
        server.expect(requestTo(GRAPHQL_URL))
                .andRespond(withSuccess(branches("""
                        [
                          {"target": {}},
                          {"target": {"history": {"nodes": [{"oid": "main2"}]}}}
                        ]"""), MediaType.APPLICATION_JSON));

        Set<String> result = githubClient.commitsSince(Instant.EPOCH);

        assertThat(result).containsExactly("main2");
    }

    @Test
    @DisplayName("WHEN the GitHub repository does not exist, THEN GithubUnavailableException is thrown")
    void commitsSince4() {
        server.expect(requestTo(GRAPHQL_URL))
                .andRespond(withSuccess("""
                        {"data": {"repository": null},
                         "errors": [{"type": "NOT_FOUND", "message": "Could not resolve to a Repository"}]}""",
                        MediaType.APPLICATION_JSON));

        assertThrows(GithubUnavailableException.class, () -> githubClient.commitsSince(Instant.EPOCH));
    }

    @Test
    @DisplayName("WHEN GitHub answers a GraphQL call with 401, THEN GithubUnavailableException is thrown")
    void commitsSince5() {
        server.expect(requestTo(GRAPHQL_URL)).andRespond(withUnauthorizedRequest());

        assertThrows(GithubUnavailableException.class, () -> githubClient.commitsSince(Instant.EPOCH));
    }

    private static String branches(String nodes) {
        return "{\"data\": {\"repository\": {\"refs\": {\"nodes\": " + nodes + "}}}}";
    }

    private static ContributionDay buildDay(String date, int count) {
        return new ContributionDayBuilder().date(LocalDate.parse(date)).count(count).build();
    }
}
