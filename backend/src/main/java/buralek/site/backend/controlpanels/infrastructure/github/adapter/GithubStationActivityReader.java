package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.application.config.ControlPanelsConfig;
import buralek.site.backend.controlpanels.application.properties.ControlPanelsProperties;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.model.StationActivityBuilder;
import buralek.site.backend.controlpanels.infrastructure.github.mapper.StationActivityMapper;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.port.GithubGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

/**
 * Reads the station activity through the GitHub integration's
 * {@link GithubGateway} port, and caches it.
 *
 * <p>One answer is cached for {@code site.control-panels.cache-ttl}, so a burst
 * of page views costs one round of GitHub calls. {@code sync} lets one request
 * refresh a stale answer while the others wait for it.
 *
 * <p>A bean of its own, because Spring applies {@code @Cacheable} only to a
 * call that comes from another bean.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GithubStationActivityReader {

    private final GithubGateway githubGateway;
    private final StationActivityMapper stationActivityMapper;
    private final ControlPanelsProperties controlPanelsProperties;
    private final Clock clock;

    /**
     * @throws GithubUnavailableException when GitHub cannot be read. Spring
     *                                    caches no exception, so the next read
     *                                    calls GitHub again.
     */
    @Cacheable(cacheNames = ControlPanelsConfig.STATION_ACTIVITY_CACHE, sync = true)
    public StationActivity read() {
        Instant now = clock.instant();
        ZoneId zone = controlPanelsProperties.timeZone();
        LocalDate today = now.atZone(zone).toLocalDate();
        Instant weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay(zone).toInstant();
        Instant heatmapStart = StationActivityMapper.firstHeatmapDay(today).atStartOfDay(zone).toInstant();

        GithubRepository repository = githubGateway.repository();
        List<WorkflowRun> runs = githubGateway.recentWorkflowRuns();
        String testReport = testReport(runs, repository);
        StationActivity activity = new StationActivityBuilder()
                .stationState(stationActivityMapper.toStationState(
                        repository.name(),
                        repository.branch(),
                        githubGateway.commitsSince(weekStart),
                        runs,
                        testReport))
                .commitActivity(stationActivityMapper.toCommitActivity(
                        githubGateway.contributionCalendar(heatmapStart, now),
                        today))
                .build();
        log.info("Read the station activity from GitHub, cached for [{}]", controlPanelsProperties.cacheTtl());
        return activity;
    }

    /**
     * The test report of the newest completed build. A running build has no
     * report yet, so the previous build's counts show beside its status.
     */
    private @Nullable String testReport(List<WorkflowRun> runs, GithubRepository repository) {
        Optional<WorkflowRun> completed = runs.stream().filter(StationActivityMapper::isCompleted).findFirst();
        if (completed.isEmpty()) {
            log.warn("No completed build of [{}] on [{}]: the test counts show no data",
                    repository.name(), repository.branch());
            return null;
        }
        String commit = completed.get().headSha();
        Optional<String> report = githubGateway.testReportSummary(commit);
        if (report.isEmpty()) {
            log.warn("Commit [{}] has no test report: the test counts show no data", commit);
        }
        return report.orElse(null);
    }
}
