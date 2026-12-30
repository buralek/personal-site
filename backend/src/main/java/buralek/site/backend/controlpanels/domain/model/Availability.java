package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

/**
 * How open the station is to new work: the gauge's reading.
 *
 * <p>Build instances with {@code new AvailabilityBuilder()}.
 *
 * @param level   which zone the needle sits in
 * @param percent 0 to 100, the needle's angle along the arc
 */
@Value.Builder
public record Availability(AvailabilityLevel level, int percent) {
}
