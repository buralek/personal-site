package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

/**
 * The station's one control panel: four instrument readings.
 *
 * <p>Availability and stack are stored; station state and commit activity
 * come from GitHub.
 *
 * <p>Build instances with {@code new ControlPanelBuilder()}.
 */
@Value.Builder
public record ControlPanel(
        Availability availability,
        StationState stationState,
        CommitActivity commitActivity,
        Stack stack) {
}
