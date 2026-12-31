package buralek.site.backend.common.cache.application.config;

import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Turns on Spring's cache annotations.
 *
 * <p>Each feature registers its own caches, with their expiry, through a
 * {@link CacheManagerCustomizer} of its own.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Fixes the set of caches to the registered ones. By default the manager
     * creates a cache for any name it is asked for, with no expiry, so a
     * misspelled name would cache forever. Here it fails the call instead.
     */
    @Bean
    public CacheManagerCustomizer<CaffeineCacheManager> registeredCachesOnly() {
        return cacheManager -> cacheManager.setCacheNames(List.of());
    }
}
