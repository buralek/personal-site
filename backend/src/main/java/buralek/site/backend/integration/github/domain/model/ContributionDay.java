package buralek.site.backend.integration.github.domain.model;

import org.immutables.value.Value;

import java.time.LocalDate;

/**
 * One day of a GitHub user's contribution calendar.
 *
 * <p>Build instances with {@code new ContributionDayBuilder()}.
 *
 * @param date  the day
 * @param count contributions that day: commits, pull requests, issues and
 *              reviews, as the user's GitHub profile counts them
 */
@Value.Builder
public record ContributionDay(LocalDate date, int count) {
}
