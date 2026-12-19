package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.model.StationActivityBuilder;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import buralek.site.backend.controlpanels.infrastructure.github.mapper.StationActivityMapper;
import buralek.site.backend.integration.github.application.properties.GithubProperties;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.infrastructure.client.GithubClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Implements the domain's {@link StationActivityProvider} port by reading
 * GitHub.
 *
 * <p>One answer is cached for {@code site.github.cache-ttl}, so a burst of
 * page views costs one round of GitHub calls. A failed read caches nothing,
 * and the lock lets one request refresh a stale answer while the others wait
 * for it.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GithubStationActivityProvider implements StationActivityProvider {

    private final GithubClient githubClient;
    private final StationActivityMapper stationActivityMapper;
    private final GithubProperties githubProperties;
    private final Clock clock;

    private final ReentrantLock refreshLock = new ReentrantLock();

    private volatile @Nullable CachedActivity cached;

    @Override
    public StationActivity fetch() {
        CachedActivity current = cached;
        if (isFresh(current)) {
            return current.activity();
        }
        refreshLock.lock();
        try {
            // Another request may have refreshed it while this one waited.
            current = cached;
            if (isFresh(current)) {
                return current.activity();
            }
            Instant now = clock.instant();
            StationActivity activity = readGithub(now);
            cached = new CachedActivity(activity, now);
            return activity;
        } finally {
            refreshLock.unlock();
        }
    }

    private boolean isFresh(@Nullable CachedActivity entry) {
        return entry != null && clock.instant().isBefore(entry.fetchedAt().plus(githubProperties.cacheTtl()));
    }

    private StationActivity readGithub(Instant now) {
        ZoneId zone = githubProperties.timeZone();
        LocalDate today = now.atZone(zone).toLocalDate();
        Instant weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay(zone).toInstant();
        Instant heatmapStart = today.minusDays(StationActivityMapper.HEATMAP_DAYS - 1).atStartOfDay(zone).toInstant();

        List<WorkflowRun> runs = githubClient.recentWorkflowRuns();
        String testReport = testReport(runs);
        StationActivity activity = new StationActivityBuilder()
                .stationState(stationActivityMapper.toStationState(
                        githubProperties.repository(),
                        githubProperties.branch(),
                        githubClient.commitsSince(weekStart),
                        runs,
                        testReport))
                .commitActivity(stationActivityMapper.toCommitActivity(
                        githubClient.contributionCalendar(heatmapStart, now),
                        today))
                .build();
        log.info("Read the station activity from GitHub, cached for [{}]", githubProperties.cacheTtl());
        return activity;
    }

    /**
     * The test report of the newest completed build. A running build has no
     * report yet, so the previous build's counts show beside its status.
     */
    private @Nullable String testReport(List<WorkflowRun> runs) {
        Optional<WorkflowRun> completed = runs.stream().filter(StationActivityMapper::isCompleted).findFirst();
        if (completed.isEmpty()) {
            log.warn("No completed run of [{}] on [{}]: the test counts show no data",
                    githubProperties.workflow(), githubProperties.branch());
            return null;
        }
        String commit = completed.get().headSha();
        Optional<String> report = githubClient.testReportSummary(commit);
        if (report.isEmpty()) {
            log.warn("Commit [{}] has no [{}] check run: the test counts show no data",
                    commit, githubProperties.testReportCheck());
        }
        return report.orElse(null);
    }

    private record CachedActivity(StationActivity activity, Instant fetchedAt) {
    }
}
