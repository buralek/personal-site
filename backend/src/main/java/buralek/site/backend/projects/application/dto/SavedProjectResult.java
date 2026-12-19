package buralek.site.backend.projects.application.dto;

import org.immutables.value.Value;

/**
 * What the application service hands the controller after a {@code PUT}.
 *
 * <p>Not a wire type: the controller sends {@code project} as the body and
 * reads {@code created} to pick {@code 201} or {@code 200}. Hence no
 * {@code @Schema}.
 *
 * @param project the stored project, shaped for the wire
 * @param created {@code true} when the url was new
 */
@Value.Builder
public record SavedProjectResult(ProjectResponse project, boolean created) {
}
