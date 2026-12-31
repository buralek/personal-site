package buralek.site.backend.admin.application.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import static org.assertj.core.api.Assertions.assertThat;

class AdminApplicationServiceTest {

    private final CacheManager cacheManager = new ConcurrentMapCacheManager("first", "second");
    private final AdminApplicationService service = new AdminApplicationService(cacheManager);

    @Test
    @DisplayName("WHEN clearing the caches, THEN every cache is empty")
    void clearCaches1() {
        cacheManager.getCache("first").put("key", "value");
        cacheManager.getCache("second").put("key", "value");

        service.clearCaches();

        assertThat(cacheManager.getCache("first").get("key")).isNull();
        assertThat(cacheManager.getCache("second").get("key")).isNull();
    }
}
