package buralek.site.backend.common.security.application.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

// Binding and validation run in a bare context: only the properties record
// and the validator, no security chain.
class AdminTokenPropertiesTest {

    private static final String VALID_TOKEN = "test-admin-token-0123456789abcdef";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class);

    @Test
    @DisplayName("WHEN the token has 32 characters or more, THEN the context starts with the token bound")
    void adminTokenProperties1() {
        contextRunner
                .withPropertyValues("site.admin.token=" + VALID_TOKEN)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(AdminTokenProperties.class).token()).isEqualTo(VALID_TOKEN);
                });
    }

    @Test
    @DisplayName("WHEN the token is shorter than 32 characters, THEN the context fails naming token")
    void adminTokenProperties2() {
        contextRunner
                .withPropertyValues("site.admin.token=too-short")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("token");
                });
    }

    @Test
    @DisplayName("WHEN no token is configured, THEN the context fails")
    void adminTokenProperties3() {
        contextRunner.run(context -> assertThat(context).hasFailed());
    }

    @Test
    @DisplayName("WHEN the properties are printed, THEN the token does not appear")
    void toString1() {
        String result = new AdminTokenProperties(VALID_TOKEN).toString();

        assertThat(result).doesNotContain(VALID_TOKEN);
    }

    // No @Configuration: the full-app test scans test classes too, and would
    // pick this class up.
    @EnableConfigurationProperties(AdminTokenProperties.class)
    static class PropertiesConfig {
    }
}
