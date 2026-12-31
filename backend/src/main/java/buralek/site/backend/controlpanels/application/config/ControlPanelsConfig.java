package buralek.site.backend.controlpanels.application.config;

import buralek.site.backend.controlpanels.application.properties.ControlPanelsProperties;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Beans the control panel needs beyond its own components, and its
 * {@link ControlPanelsProperties}.
 */
@Configuration
@EnableConfigurationProperties(ControlPanelsProperties.class)
public class ControlPanelsConfig {

    /** The cache that holds the one answer read from GitHub. */
    public static final String STATION_ACTIVITY_CACHE = "station-activity";

    /**
     * The clock that decides "now": where this week starts, and which 91 days
     * the heatmap covers. Tests pass a fixed clock instead. UTC, because each
     * caller applies the configured time zone itself.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * Registers {@value #STATION_ACTIVITY_CACHE}, with its configured lifetime.
     * Recording statistics lets the cache metrics report hits and misses.
     */
    @Bean
    public CacheManagerCustomizer<CaffeineCacheManager> stationActivityCache(ControlPanelsProperties properties) {
        return cacheManager -> cacheManager.registerCustomCache(STATION_ACTIVITY_CACHE,
                Caffeine.newBuilder().expireAfterWrite(properties.cacheTtl()).recordStats().build());
    }
}
