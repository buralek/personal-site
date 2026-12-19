package buralek.site.backend.projects.infrastructure.persistent.adapter;

import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.port.ProjectRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Implements the domain's {@link ProjectRepository} port.
 *
 * <p>Stores nothing yet: no projects table exists, so every read finds no
 * project and every write is dropped.
 */
@Component
public class ProjectPersistentRepository implements ProjectRepository {

    @Override
    public List<Project> findAll() {
        return List.of();
    }

    @Override
    public Optional<Project> findById(String url) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(String url) {
        return false;
    }

    @Override
    public Project save(Project project) {
        return project;
    }

    @Override
    public void deleteById(String url) {
        // Nothing is stored, so nothing needs removing.
    }
}
