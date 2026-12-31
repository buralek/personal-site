package buralek.site.backend.common.time.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * The clock that decides "now" for every feature. Tests pass a clock of their
 * own instead. UTC, because each caller applies its own time zone.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
