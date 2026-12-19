package buralek.site.backend.projects.domain.port;

import buralek.site.backend.projects.domain.model.Project;

import java.util.List;
import java.util.Optional;

/**
 * Where the domain reads and writes projects. Infrastructure implements it.
 *
 * <p>A project's id is its {@code url}.
 */
public interface ProjectRepository {

    /**
     * Every project, in the order readers see them: by sort order, then by url.
     *
     * <p>The order is part of the result: clients number projects by it.
     */
    List<Project> findAll();

    Optional<Project> findById(String url);

    boolean existsById(String url);

    /**
     * Stores the project under its url. It inserts a new project or replaces
     * every field of an existing one.
     *
     * @return the project as stored
     */
    Project save(Project project);

    /** Removes the project with the url. Does nothing when no project has it. */
    void deleteById(String url);
}
