package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

/**
 * What the CRT readout shows: the configured GitHub repository's live state.
 *
 * <p>Build instances with {@code new StationStateBuilder()}. The builder
 * rejects a missing attribute, except the two test counts.
 *
 * @param project         the GitHub repository's name
 * @param branch          the configured branch
 * @param commitsThisWeek commits since Monday 00:00, on every branch, each
 *                        commit counted once
 * @param testsPassing    tests that passed in the latest completed build, or
 *                        {@code null} when that build has no test report
 * @param testsTotal      tests that ran in that build, or {@code null} when it
 *                        has no test report
 * @param status          the latest build's state, such as {@code succeeded}
 */
@Value.Builder
public record StationState(
        String project,
        String branch,
        int commitsThisWeek,
        @Nullable Integer testsPassing,
        @Nullable Integer testsTotal,
        String status) {
}
