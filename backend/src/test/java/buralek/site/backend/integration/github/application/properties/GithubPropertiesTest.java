package buralek.site.backend.integration.github.application.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import java.time.Duration;
import java.time.ZoneId;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

// Binding and validation run in a bare context: only the properties record
// and the validator, no RestClient.
class GithubPropertiesTest {

    private static final String[] VALID = {
            "site.github.base-url=https://api.github.com",
            "site.github.api-version=2022-11-28",
            "site.github.connect-timeout=3s",
            "site.github.read-timeout=5s",
            "site.github.owner=buralek",
            "site.github.repository=personal-site",
            "site.github.branch=main",
            "site.github.workflow=build.yml",
            "site.github.test-report-check=test-counts",
            "site.github.time-zone=Europe/Amsterdam",
            "site.github.cache-ttl=5m",
            "site.github.token=test-github-token"
    };

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class);

    @Test
    @DisplayName("WHEN every value is set, THEN the context starts with the zone and the cache lifetime bound to their types")
    void githubProperties1() {
        contextRunner
                .withPropertyValues(VALID)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    GithubProperties properties = context.getBean(GithubProperties.class);
                    assertThat(properties.timeZone()).isEqualTo(ZoneId.of("Europe/Amsterdam"));
                    assertThat(properties.cacheTtl()).isEqualTo(Duration.ofMinutes(5));
                    assertThat(properties.testReportCheck()).isEqualTo("test-counts");
                    assertThat(properties.apiVersion()).isEqualTo("2022-11-28");
                    assertThat(properties.readTimeout()).isEqualTo(Duration.ofSeconds(5));
                });
    }

    @Test
    @DisplayName("WHEN the token is blank, THEN the context fails naming token")
    void githubProperties2() {
        contextRunner
                .withPropertyValues(VALID)
                .withPropertyValues("site.github.token=")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("token");
                });
    }

    @Test
    @DisplayName("WHEN the time zone is missing, THEN the context fails naming timeZone")
    void githubProperties3() {
        contextRunner
                .withPropertyValues(Arrays.stream(VALID)
                        .filter(value -> !value.startsWith("site.github.time-zone="))
                        .toArray(String[]::new))
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("timeZone");
                });
    }

    @Test
    @DisplayName("WHEN the properties are printed, THEN the token is masked and the other values show")
    void toString1() {
        GithubProperties properties = new GithubProperties("https://api.github.com", "2022-11-28",
                Duration.ofSeconds(3), Duration.ofSeconds(5), "buralek",
                "personal-site", "main", "build.yml", "test-counts", ZoneId.of("Europe/Amsterdam"),
                Duration.ofMinutes(5), "secret-github-token");

        assertThat(properties.toString())
                .doesNotContain("secret-github-token")
                .contains("token=***")
                .contains("repository=personal-site");
    }

    @EnableConfigurationProperties(GithubProperties.class)
    static class PropertiesConfig {
    }
}
