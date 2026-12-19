package buralek.site.backend.projects.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.SavedProject;
import buralek.site.backend.projects.domain.model.SavedProjectBuilder;
import buralek.site.backend.projects.domain.port.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serves and stores the owner's projects.
 *
 * <p>Only a read fails on an unknown url, with {@link ResourceNotFoundException}.
 * Storing creates the project. Deleting does nothing, because the project is
 * already gone.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> getProjects() {
        List<Project> projects = projectRepository.findAll();
        log.debug("Found [{}] projects", projects.size());
        return projects;
    }

    public Project getProject(String url) {
        return projectRepository.findById(url)
                .orElseThrow(() -> new ResourceNotFoundException("project", url));
    }

    /**
     * Stores the project under its url, creating or replacing it.
     *
     * <p>The existence check and the save are two calls, so two concurrent
     * writes to a new url could both report {@code created}. The station has
     * one writer, so the race cannot happen in practice.
     */
    public SavedProject putProject(Project project) {
        boolean created = !projectRepository.existsById(project.url());
        Project saved = projectRepository.save(project);
        log.info("{} project [{}]", created ? "Created" : "Replaced", saved.url());
        return new SavedProjectBuilder()
                .project(saved)
                .created(created)
                .build();
    }

    /**
     * Makes sure no project has the url. An unknown url is not an error: the
     * outcome the caller asked for already holds.
     */
    public void deleteProject(String url) {
        projectRepository.deleteById(url);
        log.info("Deleted project [{}], if it existed", url);
    }
}
