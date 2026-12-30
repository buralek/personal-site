package buralek.site.backend.transmissions.domain.service;

import buralek.site.backend.transmissions.domain.model.Transmission;
import buralek.site.backend.transmissions.domain.model.TransmissionBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

import static org.assertj.core.api.Assertions.assertThat;

// A bare bean factory supplies the rules, so the filter finds them the way it
// does in the application.
class SpamFilterTest {

    private static final Transmission TRANSMISSION = new TransmissionBuilder()
            .replyTo("visitor@example.test")
            .subject("A question")
            .body("Buy cheap stars")
            .build();

    @Test
    @DisplayName("WHEN no rule exists, THEN every transmission passes")
    void isSpam1() {
        SpamFilter spamFilter = buildSpamFilter();

        boolean result = spamFilter.isSpam(TRANSMISSION);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("WHEN one of several rules matches, THEN the transmission is spam")
    void isSpam2() {
        SpamFilter spamFilter = buildSpamFilter(
                transmission -> false,
                transmission -> transmission.body().contains("cheap"));

        boolean result = spamFilter.isSpam(TRANSMISSION);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("WHEN rules exist and none matches, THEN the transmission passes")
    void isSpam3() {
        SpamFilter spamFilter = buildSpamFilter(transmission -> false, transmission -> false);

        boolean result = spamFilter.isSpam(TRANSMISSION);

        assertThat(result).isFalse();
    }

    private static SpamFilter buildSpamFilter(SpamRule... rules) {
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        for (int i = 0; i < rules.length; i++) {
            beanFactory.addBean("rule" + i, rules[i]);
        }
        return new SpamFilter(beanFactory.getBeanProvider(SpamRule.class));
    }
}
