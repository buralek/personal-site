package buralek.site.backend.admin.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

/**
 * The owner's operations on the running backend.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminApplicationService {

    private final CacheManager cacheManager;

    /** Empties every cache. The next read of each one goes to its source. */
    public void clearCaches() {
        for (String name : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                // Not clear(): Spring lets a cache defer that one.
                cache.invalidate();
            }
        }
        log.info("Cleared the caches {}", cacheManager.getCacheNames());
    }
}
