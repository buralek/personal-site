package buralek.site.backend.transmissions.domain.service;

import buralek.site.backend.transmissions.domain.model.Transmission;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * Decides whether a transmission is spam. One matching {@link SpamRule} is
 * enough. No rule exists yet, so every transmission passes.
 *
 * <p>The rules come through an {@link ObjectProvider}, because Spring refuses
 * to inject a {@code List} of beans when there are none.
 */
@Service
@RequiredArgsConstructor
public class SpamFilter {

    private final ObjectProvider<SpamRule> spamRules;

    public boolean isSpam(Transmission transmission) {
        return spamRules.stream().anyMatch(rule -> rule.isSpam(transmission));
    }
}
