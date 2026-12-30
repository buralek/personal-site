package buralek.site.backend.integration.github.application.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import java.time.Duration;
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
            "site.github.test-report-context=test-counts",
            // Shaped like a real fine-grained token: letters, digits and "_".
            "site.github.token=github_pat_11TEST0TOKEN_abc123"
    };

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class);

    @Test
    @DisplayName("WHEN every value is set, THEN the context starts with the timeouts bound as durations")
    void githubProperties1() {
        contextRunner
                .withPropertyValues(VALID)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    GithubProperties properties = context.getBean(GithubProperties.class);
                    assertThat(properties.connectTimeout()).isEqualTo(Duration.ofSeconds(3));
                    assertThat(properties.testReportContext()).isEqualTo("test-counts");
                    assertThat(properties.apiVersion()).isEqualTo("2022-11-28");
                    assertThat(properties.readTimeout()).isEqualTo(Duration.ofSeconds(5));
                    assertThat(properties.owner()).isEqualTo("buralek");
                    assertThat(properties.repository()).isEqualTo("personal-site");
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
    @DisplayName("WHEN the owner is missing, THEN the context fails naming owner")
    void githubProperties3() {
        contextRunner
                .withPropertyValues(Arrays.stream(VALID)
                        .filter(value -> !value.startsWith("site.github.owner="))
                        .toArray(String[]::new))
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("owner");
                });
    }

    // Spring keeps an unresolved placeholder as literal text. The pattern is
    // what turns an unset environment variable into a failed startup. The
    // variable names exist nowhere, so a developer's own environment cannot
    // resolve them.
    @ParameterizedTest
    @CsvSource({
            "owner, UNSET_TEST_GITHUB_OWNER",
            "repository, UNSET_TEST_GITHUB_REPOSITORY",
            "token, UNSET_TEST_GITHUB_TOKEN"
    })
    @DisplayName("WHEN a value's environment variable is unset, THEN the context fails naming that value")
    void githubProperties4(String property, String variable) {
        contextRunner
                .withPropertyValues(VALID)
                .withPropertyValues("site.github." + property + "=${" + variable + "}")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining(property);
                });
    }

    @Test
    @DisplayName("WHEN a repository name holds a dot and a classic token is set, THEN the context starts")
    void githubProperties5() {
        contextRunner
                .withPropertyValues(VALID)
                .withPropertyValues("site.github.repository=buralek.github.io",
                        "site.github.token=ghp_0123456789abcdefABCDEF")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    @DisplayName("WHEN the properties are printed, THEN the token is masked and the other values show")
    void toString1() {
        GithubProperties properties = new GithubProperties("https://api.github.com", "2022-11-28",
                Duration.ofSeconds(3), Duration.ofSeconds(5), "buralek",
                "personal-site", "main", "build.yml", "test-counts", "secret-github-token");

        assertThat(properties.toString())
                .doesNotContain("secret-github-token")
                .contains("token=***")
                .contains("repository=personal-site");
    }

    @EnableConfigurationProperties(GithubProperties.class)
    static class PropertiesConfig {
    }
}
