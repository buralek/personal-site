package buralek.site.backend.transmissions.domain.service;

import buralek.site.backend.transmissions.domain.model.Transmission;

/**
 * One reason to call a transmission spam. {@link SpamFilter} asks every bean
 * of this type, so a new rule is one {@code @Component}.
 */
public interface SpamRule {

    boolean isSpam(Transmission transmission);
}
