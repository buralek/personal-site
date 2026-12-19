package buralek.site.backend.projects.domain.model;

import org.immutables.value.Value;

/**
 * The outcome of storing a project under its url.
 *
 * <p>Build instances with {@code new SavedProjectBuilder()}.
 *
 * @param project the project as stored
 * @param created {@code true} when the url was new, {@code false} when an
 *                existing project was replaced
 */
@Value.Builder
public record SavedProject(Project project, boolean created) {
}
