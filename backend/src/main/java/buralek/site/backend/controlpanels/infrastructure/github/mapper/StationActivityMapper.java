package buralek.site.backend.controlpanels.infrastructure.github.mapper;

import buralek.site.backend.controlpanels.domain.model.CommitActivity;
import buralek.site.backend.controlpanels.domain.model.CommitActivityBuilder;
import buralek.site.backend.controlpanels.domain.model.StationState;
import buralek.site.backend.controlpanels.domain.model.StationStateBuilder;
import buralek.site.backend.integration.github.domain.model.ContributionDay;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns what GitHub reports into the panel's two live readings: the CRT's
 * station state and the heat grid's commit activity.
 */
@Slf4j
@Component
public class StationActivityMapper {

    /** How many days the heat grid shows: 13 weeks, the request's day last. */
    public static final int HEATMAP_DAYS = 91;

    /** The faintest cell, so a day without contributions still shows as a cell. */
    static final double HEATMAP_FLOOR = 0.1;

    static final String COMPLETED = "completed";

    /** The CI job writes the test report as snake_case JSON. */
    private static final JsonMapper TEST_REPORT_READER = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .build();

    /**
     * The CRT readout.
     *
     * @param project         the GitHub repository's name
     * @param branch          the configured branch
     * @param commitsThisWeek every commit id since Monday, each once
     * @param runs            the workflow's recent runs, newest first
     * @param testReport      the test report commit status's description, or
     *                        {@code null} when the latest completed build has
     *                        none
     */
    public StationState toStationState(String project, String branch, Set<String> commitsThisWeek,
                                       List<WorkflowRun> runs, @Nullable String testReport) {
        TestCounts counts = parseTestReport(testReport);
        return new StationStateBuilder()
                .project(project)
                .branch(branch)
                .commitsThisWeek(commitsThisWeek.size())
                .testsPassing(counts == null ? null : counts.testsPassing())
                .testsTotal(counts == null ? null : counts.testsTotal())
                .status(status(runs))
                .build();
    }

    /**
     * The heat grid for the {@value #HEATMAP_DAYS} days ending on
     * {@code lastDay}, oldest first.
     *
     * <p>Each cell is the day's contributions divided by the busiest day's,
     * never below {@value #HEATMAP_FLOOR}. A day GitHub does not list counts
     * as none. {@code total} sums the window's days.
     */
    public CommitActivity toCommitActivity(List<ContributionDay> days, LocalDate lastDay) {
        LocalDate firstDay = lastDay.minusDays(HEATMAP_DAYS - 1);
        Map<LocalDate, Integer> countByDay = new HashMap<>();
        for (ContributionDay day : days) {
            if (!day.date().isBefore(firstDay) && !day.date().isAfter(lastDay)) {
                countByDay.merge(day.date(), day.count(), Integer::sum);
            }
        }
        int busiest = countByDay.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        int total = countByDay.values().stream().mapToInt(Integer::intValue).sum();
        List<Double> heatmap = new ArrayList<>(HEATMAP_DAYS);
        for (int offset = 0; offset < HEATMAP_DAYS; offset++) {
            int count = countByDay.getOrDefault(firstDay.plusDays(offset), 0);
            heatmap.add(busiest == 0 ? HEATMAP_FLOOR : Math.max(HEATMAP_FLOOR, (double) count / busiest));
        }
        return new CommitActivityBuilder()
                .total(total)
                .heatmap(heatmap)
                .build();
    }

    /** Whether a run has finished, whatever its conclusion. */
    public static boolean isCompleted(WorkflowRun run) {
        return COMPLETED.equals(run.status());
    }

    /**
     * The newest run's state in the panel's words. Every status before
     * {@code completed} counts as in progress: {@code queued},
     * {@code in_progress}, and GitHub's rarer {@code waiting} and
     * {@code pending}.
     */
    private static String status(List<WorkflowRun> runs) {
        if (runs.isEmpty()) {
            return "unknown";
        }
        WorkflowRun latest = runs.getFirst();
        if (!isCompleted(latest)) {
            return "in progress";
        }
        return "success".equals(latest.conclusion()) ? "succeeded" : "failed";
    }

    /**
     * The two counts, or {@code null} when there is no report or it does
     * not hold two sane counts. A bad report is the CI job's fault, not a
     * GitHub outage, so it never fails the panel.
     */
    private static @Nullable TestCounts parseTestReport(@Nullable String testReport) {
        if (testReport == null) {
            return null;
        }
        TestCounts counts;
        try {
            counts = TEST_REPORT_READER.readValue(testReport, TestCounts.class);
        } catch (JacksonException e) {
            log.warn("The test report is not JSON: [{}]", testReport);
            return null;
        }
        if (counts == null || counts.testsPassing() == null || counts.testsTotal() == null
                || counts.testsPassing() < 0 || counts.testsPassing() > counts.testsTotal()) {
            log.warn("The test report holds no valid counts: [{}]", testReport);
            return null;
        }
        return counts;
    }

    /** The test report's JSON: {@code {"tests_passing": 382, "tests_total": 384}}. */
    record TestCounts(@Nullable Integer testsPassing, @Nullable Integer testsTotal) {
    }
}
