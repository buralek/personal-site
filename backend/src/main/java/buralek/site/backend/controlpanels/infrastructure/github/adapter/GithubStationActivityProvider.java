package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.controlpanels.application.properties.ControlPanelsProperties;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.model.StationActivityBuilder;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import buralek.site.backend.controlpanels.infrastructure.github.mapper.StationActivityMapper;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.GithubRepository;
import buralek.site.backend.integration.github.domain.model.WorkflowRun;
import buralek.site.backend.integration.github.domain.port.GithubGateway;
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
 * GitHub through the GitHub integration's {@link GithubGateway} port.
 *
 * <p>One answer is cached for {@code site.control-panels.cache-ttl}, so a burst of
 * page views costs one round of GitHub calls. The lock lets one request refresh
 * a stale answer while the others wait for it.
 *
 * <p>A failed read answers empty, so the panel still shows its stored parts.
 * It caches nothing, so the next read calls GitHub again, and a fixed token
 * shows at once.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GithubStationActivityProvider implements StationActivityProvider {

    private final GithubGateway githubGateway;
    private final StationActivityMapper stationActivityMapper;
    private final ControlPanelsProperties controlPanelsProperties;
    private final Clock clock;

    private final ReentrantLock refreshLock = new ReentrantLock();

    private volatile @Nullable CachedActivity cached;

    @Override
    public Optional<StationActivity> fetch() {
        CachedActivity current = cached;
        if (isFresh(current)) {
            return Optional.of(current.activity());
        }
        refreshLock.lock();
        try {
            // Another request may have refreshed it while this one waited.
            current = cached;
            if (isFresh(current)) {
                return Optional.of(current.activity());
            }
            Instant now = clock.instant();
            StationActivity activity = readGithub(now);
            cached = new CachedActivity(activity, now);
            return Optional.of(activity);
        } catch (GithubUnavailableException e) {
            log.warn("GitHub could not be read: the station state and commit activity show no data", e);
            return Optional.empty();
        } finally {
            refreshLock.unlock();
        }
    }

    private boolean isFresh(@Nullable CachedActivity entry) {
        return entry != null && clock.instant().isBefore(entry.fetchedAt().plus(controlPanelsProperties.cacheTtl()));
    }

    private StationActivity readGithub(Instant now) {
        ZoneId zone = controlPanelsProperties.timeZone();
        LocalDate today = now.atZone(zone).toLocalDate();
        Instant weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay(zone).toInstant();
        Instant heatmapStart = today.minusDays(StationActivityMapper.HEATMAP_DAYS - 1).atStartOfDay(zone).toInstant();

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

    private record CachedActivity(StationActivity activity, Instant fetchedAt) {
    }
}
