package buralek.site.backend.projects.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

import java.util.List;

/**
 * The payload of {@code GET /projects}.
 *
 * <p>An object around the list, never a bare array, so the collection can
 * later gain a cursor or a total without breaking clients.
 */
@Value.Builder
@Schema(description = "Every project, in the order readers see them.")
public record ProjectsResponse(
        @Schema(description = "Every project, sorted by sort_order, then url. Clients need not sort.")
        List<ProjectResponse> projects) {

    public ProjectsResponse {
        projects = List.copyOf(projects);
    }
}
