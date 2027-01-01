package buralek.site.backend.cvs.domain.model;

import org.immutables.value.Value;

/**
 * The outcome of storing the CV.
 *
 * <p>Build instances with {@code new SavedCvBuilder()}.
 *
 * @param cv      the CV as stored
 * @param created {@code true} when no CV was stored before, {@code false}
 *                when an existing one was replaced
 */
@Value.Builder
public record SavedCv(Cv cv, boolean created) {
}
