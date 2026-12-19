package buralek.site.backend.projects.application.service;

import buralek.site.backend.projects.application.dto.ProjectRequest;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.application.dto.SavedProjectResult;
import buralek.site.backend.projects.application.dto.SavedProjectResultBuilder;
import buralek.site.backend.projects.application.mapper.ProjectMapper;
import buralek.site.backend.projects.domain.model.SavedProject;
import buralek.site.backend.projects.domain.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The projects use cases: translates between the wire and the domain.
 */
@Service
@RequiredArgsConstructor
public class ProjectApplicationService {

    private final ProjectService projectService;
    private final ProjectMapper projectMapper;

    public ProjectsResponse getProjects() {
        return projectMapper.toProjectsResponse(projectService.getProjects());
    }

    public ProjectResponse getProject(String url) {
        return projectMapper.toProjectResponse(projectService.getProject(url));
    }

    public SavedProjectResult putProject(String url, ProjectRequest request) {
        SavedProject saved = projectService.putProject(projectMapper.toProject(url, request));
        return new SavedProjectResultBuilder()
                .project(projectMapper.toProjectResponse(saved.project()))
                .created(saved.created())
                .build();
    }

    public void deleteProject(String url) {
        projectService.deleteProject(url);
    }
}
