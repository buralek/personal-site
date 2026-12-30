package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

/**
 * The panel's dynamic half, read from GitHub in one go.
 *
 * <p>Build instances with {@code new StationActivityBuilder()}.
 *
 * @param stationState   the CRT readout
 * @param commitActivity the heat grid
 */
@Value.Builder
public record StationActivity(StationState stationState, CommitActivity commitActivity) {
}
