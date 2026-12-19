package buralek.site.backend.controlpanels.application.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import java.time.Duration;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

// Binding and validation run in a bare context: only the properties record
// and the validator.
class ControlPanelsPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class);

    @Test
    @DisplayName("WHEN both values are set, THEN the zone and the cache lifetime bind to their types")
    void controlPanelsProperties1() {
        contextRunner
                .withPropertyValues("site.control-panels.time-zone=Europe/Amsterdam",
                        "site.control-panels.cache-ttl=5m")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    ControlPanelsProperties properties = context.getBean(ControlPanelsProperties.class);
                    assertThat(properties.timeZone()).isEqualTo(ZoneId.of("Europe/Amsterdam"));
                    assertThat(properties.cacheTtl()).isEqualTo(Duration.ofMinutes(5));
                });
    }

    @Test
    @DisplayName("WHEN the time zone is missing, THEN the context fails naming timeZone")
    void controlPanelsProperties2() {
        contextRunner
                .withPropertyValues("site.control-panels.cache-ttl=5m")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("timeZone");
                });
    }

    @Test
    @DisplayName("WHEN the cache lifetime is missing, THEN the context fails naming cacheTtl")
    void controlPanelsProperties3() {
        contextRunner
                .withPropertyValues("site.control-panels.time-zone=Europe/Amsterdam")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("cacheTtl");
                });
    }

    @EnableConfigurationProperties(ControlPanelsProperties.class)
    static class PropertiesConfig {
    }
}
