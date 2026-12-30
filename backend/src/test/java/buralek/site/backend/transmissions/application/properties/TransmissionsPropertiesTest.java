package buralek.site.backend.transmissions.application.properties;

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
// and the validator.
class TransmissionsPropertiesTest {

    private static final String[] VALID_VALUES = {
            "site.transmissions.from=station@example.test",
            "site.transmissions.recipient=owner@example.test",
            "site.transmissions.window=1h",
            "site.transmissions.sender-window-limit=5",
            "site.transmissions.sender-total-limit=20",
            "site.transmissions.site-window-limit=30"};

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class);

    @Test
    @DisplayName("WHEN every value is set, THEN the addresses, the window and the limits bind to their types")
    void transmissionsProperties1() {
        contextRunner
                .withPropertyValues(VALID_VALUES)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(TransmissionsProperties.class))
                            .isEqualTo(new TransmissionsProperties(
                                    "station@example.test", "owner@example.test", Duration.ofHours(1), 5, 20, 30));
                });
    }

    @ParameterizedTest
    @CsvSource({
            "from, from",
            "recipient, recipient",
            "window, window",
            "sender-window-limit, senderWindowLimit",
            "sender-total-limit, senderTotalLimit",
            "site-window-limit, siteWindowLimit"})
    @DisplayName("WHEN one value is missing, THEN the context fails naming it")
    void transmissionsProperties2(String property, String field) {
        String[] otherValues = Arrays.stream(VALID_VALUES)
                .filter(value -> !value.startsWith("site.transmissions." + property + "="))
                .toArray(String[]::new);

        contextRunner
                .withPropertyValues(otherValues)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining(field);
                });
    }

    @Test
    @DisplayName("WHEN a limit is zero, THEN the context fails naming it")
    void transmissionsProperties3() {
        contextRunner
                .withPropertyValues(VALID_VALUES)
                .withPropertyValues("site.transmissions.site-window-limit=0")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("siteWindowLimit");
                });
    }

    // Spring leaves the placeholder of an unset environment variable as text.
    @ParameterizedTest
    @CsvSource({
            "from, ${SITE_MAIL_USERNAME_UNSET}",
            "recipient, ${SITE_MAIL_RECIPIENT_UNSET}"})
    @DisplayName("WHEN an address's environment variable is unset, THEN the context fails naming the address")
    void transmissionsProperties4(String property, String placeholder) {
        contextRunner
                .withPropertyValues(VALID_VALUES)
                .withPropertyValues("site.transmissions." + property + "=" + placeholder)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).rootCause().hasMessageContaining(property);
                });
    }

    @EnableConfigurationProperties(TransmissionsProperties.class)
    static class PropertiesConfig {
    }
}
