package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.application.properties.ControlPanelsProperties;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.infrastructure.github.mapper.StationActivityMapper;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.GithubRepositoryBuilder;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.model.WorkflowRunBuilder;
import buralek.site.backend.integration.github.domain.port.GithubGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// The GitHub port is a mock; the mapper is the real one, so the readings are the ones
// production would build. No Spring runs here, so nothing is cached: StationActivityCacheTest covers that.
@ExtendWith(MockitoExtension.class)
class GithubStationActivityReaderTest {

    private static final ControlPanelsProperties PROPERTIES =
            new ControlPanelsProperties(ZoneId.of("Europe/Amsterdam"), Duration.ofMinutes(5));

    private static final GithubRepository REPOSITORY =
            new GithubRepositoryBuilder().owner("buralek").name("personal-site").branch("main").build();

    /** Monday 21 December 2026, 10:00 in Amsterdam. */
    private static final Instant MONDAY_MORNING = Instant.parse("2026-12-21T09:00:00Z");

    @Mock
    private GithubGateway githubGateway;

    private final TestClock clock = new TestClock(MONDAY_MORNING);

    private GithubStationActivityReader reader;

    @BeforeEach
    void setUp() {
        reader = new GithubStationActivityReader(githubGateway, new StationActivityMapper(), PROPERTIES, clock);
    }

    @Test
    @DisplayName("WHEN it is Sunday night in Amsterdam, THEN commits are counted from the Monday six days before")
    void read1() {
        clock.now = Instant.parse("2026-12-20T22:30:00Z");
        stubGithub(List.of());

        reader.read();

        verify(githubGateway).commitsSince(Instant.parse("2026-12-13T23:00:00Z"));
    }

    @Test
    @DisplayName("WHEN it is just after midnight on Monday in Amsterdam, THEN commits are counted from that midnight")
    void read2() {
        clock.now = Instant.parse("2026-12-20T23:05:00Z");
        stubGithub(List.of());

        reader.read();

        verify(githubGateway).commitsSince(Instant.parse("2026-12-20T23:00:00Z"));
    }

    @Test
    @DisplayName("WHEN fetching, THEN the calendar runs from the first Sunday of 13 whole weeks, midnight in Amsterdam, to now")
    void read3() {
        stubGithub(List.of());

        StationActivity result = reader.read();

        verify(githubGateway).contributionCalendar(Instant.parse("2026-09-26T22:00:00Z"), MONDAY_MORNING);
        assertThat(result.commitActivity().heatmap()).hasSize(91);
    }

    @Test
    @DisplayName("WHEN the newest run is still running, THEN the test report comes from the newest completed run")
    void read4() {
        stubGithub(List.of(run("in_progress", null, "new111"), run("completed", "success", "old222")));
        when(githubGateway.testReportSummary("old222"))
                .thenReturn(Optional.of("{\"tests_passing\": 382, \"tests_total\": 384}"));

        StationActivity result = reader.read();

        assertThat(result.stationState().status()).isEqualTo("in progress");
        assertThat(result.stationState().testsPassing()).isEqualTo(382);
        assertThat(result.stationState().testsTotal()).isEqualTo(384);
    }

    @Test
    @DisplayName("WHEN no run has completed, THEN no test report is read and both counts are null")
    void read5() {
        stubGithub(List.of(run("queued", null, "new111")));

        StationActivity result = reader.read();

        verify(githubGateway, never()).testReportSummary(any());
        assertThat(result.stationState().testsPassing()).isNull();
        assertThat(result.stationState().testsTotal()).isNull();
    }

    @Test
    @DisplayName("WHEN the completed run's commit has no test report, THEN both counts are null")
    void read6() {
        stubGithub(List.of(run("completed", "success", "old222")));
        when(githubGateway.testReportSummary("old222")).thenReturn(Optional.empty());

        StationActivity result = reader.read();

        assertThat(result.stationState().testsPassing()).isNull();
        assertThat(result.stationState().status()).isEqualTo("succeeded");
    }

    private void stubGithub(List<WorkflowRun> runs) {
        when(githubGateway.repository()).thenReturn(REPOSITORY);
        when(githubGateway.recentWorkflowRuns()).thenReturn(runs);
        when(githubGateway.commitsSince(any())).thenReturn(Set.of());
        when(githubGateway.contributionCalendar(any(), any())).thenReturn(List.of());
    }

    private static WorkflowRun run(String status, String conclusion, String headSha) {
        return new WorkflowRunBuilder().status(status).conclusion(conclusion).headSha(headSha).build();
    }

    /** A clock whose instant the test sets. */
    private static final class TestClock extends Clock {

        private Instant now;

        private TestClock(Instant now) {
            this.now = now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
