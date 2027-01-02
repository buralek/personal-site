package buralek.site.backend.projects.domain.model;

/**
 * How much of a project exists on this website.
 *
 * <p>Three values, and clients print a legend of every one. A value the legend
 * cannot explain must not exist.
 */
public enum ProjectState {
    /** The project exists on the website and is complete. */
    LIVE,
    /** The project exists on the website, but some features are not ready. */
    SHIPPING,
    /** The project does not exist on the website. */
    ON_RECONSTRUCTION
}
