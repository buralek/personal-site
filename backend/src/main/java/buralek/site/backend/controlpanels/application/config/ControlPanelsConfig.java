package buralek.site.backend.controlpanels.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Beans the control panel needs beyond its own components.
 */
@Configuration
public class ControlPanelsConfig {

    /**
     * The clock that decides "now": where this week starts, which 91 days the
     * heatmap covers, and when a cached GitHub answer goes stale. Tests pass
     * a fixed clock instead. UTC, because each caller applies the configured
     * time zone itself.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
