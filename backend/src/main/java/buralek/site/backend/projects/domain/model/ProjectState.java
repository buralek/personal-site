package buralek.site.backend.projects.domain.model;

/**
 * How far along a project is.
 *
 * <p>Four values, and clients print a legend of every one. A value the legend
 * cannot explain must not exist.
 */
public enum ProjectState {
    LIVE,
    SHIPPING,
    EXPERIMENT,
    ARCHIVED
}
