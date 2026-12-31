package buralek.site.backend.controlpanels.infrastructure.github.adapter;

import buralek.site.backend.admin.application.service.AdminApplicationService;
import buralek.site.backend.common.cache.application.config.CacheConfig;
import buralek.site.backend.common.time.application.config.ClockConfig;
import buralek.site.backend.controlpanels.application.config.ControlPanelsConfig;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.infrastructure.github.mapper.StationActivityMapper;
import buralek.site.backend.integration.github.domain.exception.GithubUnavailableException;
import buralek.site.backend.integration.github.domain.model.GithubRepositoryBuilder;
import buralek.site.backend.integration.github.domain.port.GithubGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Spring runs here because the cache lives in its proxy around the reader. The
// GitHub port is a mock, so each call to it is one round of GitHub calls.
@SpringJUnitConfig({
        CacheConfig.class,
        ClockConfig.class,
        ControlPanelsConfig.class,
        StationActivityMapper.class,
        GithubStationActivityReader.class,
        GithubStationActivityProvider.class,
        AdminApplicationService.class
})
@ImportAutoConfiguration(CacheAutoConfiguration.class)
@TestPropertySource(properties = {
        "site.control-panels.time-zone=Europe/Amsterdam",
        "site.control-panels.cache-ttl=7m"
})
class StationActivityCacheTest {

    @Autowired
    private GithubStationActivityProvider provider;

    @Autowired
    private AdminApplicationService adminApplicationService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private GithubGateway githubGateway;

    @BeforeEach
    void setUp() {
        // The tests share one Spring context, and so one cache.
        adminApplicationService.clearCaches();
        when(githubGateway.repository()).thenReturn(
                new GithubRepositoryBuilder().owner("buralek").name("personal-site").branch("main").build());
        when(githubGateway.recentWorkflowRuns()).thenReturn(List.of());
        when(githubGateway.commitsSince(any())).thenReturn(Set.of());
        when(githubGateway.contributionCalendar(any(), any())).thenReturn(List.of());
    }

    @Test
    @DisplayName("WHEN a second read follows, THEN it gets the cached answer and GitHub is not called again")
    void cache1() {
        StationActivity first = provider.fetch().orElseThrow();
        StationActivity second = provider.fetch().orElseThrow();

        assertThat(second).isSameAs(first);
        verify(githubGateway, times(1)).recentWorkflowRuns();
    }

    @Test
    @DisplayName("WHEN a read fails, THEN nothing is cached and the next read calls GitHub again")
    void cache2() {
        when(githubGateway.recentWorkflowRuns())
                .thenThrow(new GithubUnavailableException("GitHub is down"))
                .thenReturn(List.of());

        Optional<StationActivity> failed = provider.fetch();
        Optional<StationActivity> next = provider.fetch();

        assertThat(failed).isEmpty();
        assertThat(next).isPresent();
    }

    @Test
    @DisplayName("WHEN the caches are cleared, THEN the next read calls GitHub again")
    void cache3() {
        provider.fetch();
        adminApplicationService.clearCaches();
        provider.fetch();

        verify(githubGateway, times(2)).recentWorkflowRuns();
    }

    @Test
    @DisplayName("WHEN the cache is registered, THEN its entries expire after the configured lifetime")
    void cache4() {
        CaffeineCache cache = (CaffeineCache) cacheManager.getCache(ControlPanelsConfig.STATION_ACTIVITY_CACHE);

        assertThat(cache).isNotNull();
        assertThat(cache.getNativeCache().policy().expireAfterWrite().orElseThrow().getExpiresAfter())
                .isEqualTo(Duration.ofMinutes(7));
    }

    @Test
    @DisplayName("WHEN asking for a cache nobody registered, THEN there is none")
    void cache5() {
        assertThat(cacheManager.getCache("station-activty")).isNull();
    }
}
