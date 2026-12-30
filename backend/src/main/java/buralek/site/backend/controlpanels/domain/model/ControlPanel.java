package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

/**
 * The station's one control panel: four instrument readings.
 *
 * <p>Availability and stack are stored; station state and commit activity
 * come from GitHub. Both GitHub readings are {@code null} together when
 * GitHub cannot be read.
 *
 * <p>Build instances with {@code new ControlPanelBuilder()}.
 */
@Value.Builder
public record ControlPanel(
        Availability availability,
        @Nullable StationState stationState,
        @Nullable CommitActivity commitActivity,
        Stack stack) {
}
