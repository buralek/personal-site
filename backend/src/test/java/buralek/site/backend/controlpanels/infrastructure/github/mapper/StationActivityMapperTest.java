package buralek.site.backend.controlpanels.infrastructure.github.mapper;

import buralek.site.backend.controlpanels.domain.model.CommitActivity;
import buralek.site.backend.controlpanels.domain.model.StationState;
import buralek.site.backend.integration.github.domain.model.ContributionDay;
import buralek.site.backend.integration.github.domain.model.ContributionDayBuilder;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.model.WorkflowRunBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class StationActivityMapperTest {

    /** A Monday, so its week has five days still to come. */
    private static final LocalDate TODAY = LocalDate.parse("2026-12-21");
    private static final LocalDate FIRST_DAY = LocalDate.parse("2026-09-27");
    private static final String REPORT = "{\"tests_passing\": 382, \"tests_total\": 384}";

    private final StationActivityMapper mapper = new StationActivityMapper();

    @Test
    @DisplayName("WHEN mapping the station state, THEN project and branch pass through and the commit ids are counted")
    void toStationState1() {
        StationState result = mapper.toStationState("personal-site", "main", Set.of("a1", "b2", "c3"),
                List.of(run("completed", "success")), REPORT);

        assertThat(result.project()).isEqualTo("personal-site");
        assertThat(result.branch()).isEqualTo("main");
        assertThat(result.commitsThisWeek()).isEqualTo(3);
    }

    @Test
    @DisplayName("WHEN the test report holds both counts, THEN tests_passing and tests_total come from it")
    void toStationState2() {
        StationState result = mapper.toStationState("personal-site", "main", Set.of(),
                List.of(run("completed", "success")), REPORT);

        assertThat(result.testsPassing()).isEqualTo(382);
        assertThat(result.testsTotal()).isEqualTo(384);
    }

    @Test
    @DisplayName("WHEN there is no test report, THEN both test counts are null")
    void toStationState3() {
        StationState result = mapper.toStationState("personal-site", "main", Set.of(),
                List.of(run("completed", "success")), null);

        assertThat(result.testsPassing()).isNull();
        assertThat(result.testsTotal()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "passing 382/384",
            "{\"tests_passing\": 382}",
            "{\"tests_passing\": 385, \"tests_total\": 384}",
            "{\"tests_passing\": -1, \"tests_total\": 384}",
            "{\"tests_passing\": \"many\", \"tests_total\": 384}",
            "null"
    })
    @DisplayName("WHEN the test report is malformed, THEN both test counts are null and nothing fails")
    void toStationState4(String report) {
        StationState result = mapper.toStationState("personal-site", "main", Set.of(),
                List.of(run("completed", "success")), report);

        assertThat(result.testsPassing()).isNull();
        assertThat(result.testsTotal()).isNull();
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "queued, null, in progress",
            "in_progress, null, in progress",
            "waiting, null, in progress",
            "completed, success, succeeded",
            "completed, failure, failed",
            "completed, cancelled, failed",
            "completed, timed_out, failed"
    })
    @DisplayName("WHEN the newest run has a GitHub status and conclusion, THEN status is the panel's word for it")
    void toStationState5(String status, String conclusion, String expected) {
        StationState result = mapper.toStationState("personal-site", "main", Set.of(),
                List.of(run(status, conclusion), run("completed", "success")), null);

        assertThat(result.status()).isEqualTo(expected);
    }

    @Test
    @DisplayName("WHEN the workflow has no runs, THEN status is unknown")
    void toStationState6() {
        StationState result = mapper.toStationState("personal-site", "main", Set.of(), List.of(), null);

        assertThat(result.status()).isEqualTo("unknown");
    }

    @Test
    @DisplayName("WHEN mapping the commit activity, THEN the heatmap has 91 cells")
    void toCommitActivity1() {
        CommitActivity result = mapper.toCommitActivity(List.of(day(TODAY, 3)), TODAY);

        assertThat(result.heatmap()).hasSize(91);
    }

    @Test
    @DisplayName("WHEN days differ, THEN the busiest day is 1, others scale by the root of their share, oldest first")
    void toCommitActivity2() {
        CommitActivity result = mapper.toCommitActivity(List.of(
                day(FIRST_DAY, 4),
                day(TODAY.minusDays(1), 1),
                day(TODAY, 16)), TODAY);

        assertThat(result.heatmap().getFirst()).isCloseTo(0.7, within(1e-9));
        assertThat(result.heatmap().get(84)).isCloseTo(0.55, within(1e-9));
        assertThat(result.heatmap().get(85)).isCloseTo(1.0, within(1e-9));
    }

    @Test
    @DisplayName("WHEN a day has one contribution beside a very busy day, THEN it is still far brighter than an empty day")
    void toCommitActivity3() {
        CommitActivity result = mapper.toCommitActivity(List.of(
                day(TODAY.minusDays(1), 1),
                day(TODAY, 100)), TODAY);

        assertThat(result.heatmap().get(84)).isCloseTo(0.46, within(1e-9));
        assertThat(result.heatmap().get(50)).isEqualTo(0.1);
    }

    @Test
    @DisplayName("WHEN the window has no contributions, THEN all 91 cells are 0.1 and total is 0")
    void toCommitActivity4() {
        CommitActivity result = mapper.toCommitActivity(List.of(day(TODAY, 0)), TODAY);

        assertThat(result.heatmap()).hasSize(91).containsOnly(0.1);
        assertThat(result.total()).isZero();
    }

    @Test
    @DisplayName("WHEN days fall before the window or after today, THEN they count toward neither total nor the busiest day")
    void toCommitActivity5() {
        CommitActivity result = mapper.toCommitActivity(List.of(
                day(FIRST_DAY.minusDays(1), 50),
                day(FIRST_DAY, 4),
                day(TODAY, 1),
                day(TODAY.plusDays(1), 50)), TODAY);

        assertThat(result.total()).isEqualTo(5);
        assertThat(result.heatmap().getFirst()).isCloseTo(1.0, within(1e-9));
        assertThat(result.heatmap().get(85)).isCloseTo(0.7, within(1e-9));
    }

    @Test
    @DisplayName("WHEN the current week is not over, THEN its coming days are empty cells that complete it")
    void toCommitActivity6() {
        CommitActivity result = mapper.toCommitActivity(List.of(day(TODAY, 3)), TODAY);

        assertThat(result.heatmap().subList(86, 91)).containsOnly(0.1);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-26, 2026-09-27",
            "2026-12-27, 2026-10-04",
            "2026-12-31, 2026-10-04"
    })
    @DisplayName("WHEN today is any weekday, THEN the grid starts on the Sunday 13 whole weeks need")
    void firstHeatmapDay1(LocalDate today, LocalDate expected) {
        assertThat(StationActivityMapper.firstHeatmapDay(today)).isEqualTo(expected);
    }

    private static WorkflowRun run(String status, String conclusion) {
        return new WorkflowRunBuilder().status(status).conclusion(conclusion).headSha("sha").build();
    }

    private static ContributionDay day(LocalDate date, int count) {
        return new ContributionDayBuilder().date(date).count(count).build();
    }
}
