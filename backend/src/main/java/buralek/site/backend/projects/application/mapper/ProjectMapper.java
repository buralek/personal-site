package buralek.site.backend.projects.application.mapper;

import buralek.site.backend.projects.application.dto.ProjectRequest;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectResponseBuilder;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.application.dto.ProjectsResponseBuilder;
import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Maps projects between the wire and the domain model, in both directions.
 */
@Service
public class ProjectMapper {

    /** Keeps the list order: clients number projects by their position. */
    public ProjectsResponse toProjectsResponse(List<Project> projects) {
        return new ProjectsResponseBuilder()
                .projects(projects.stream().map(this::toProjectResponse).toList())
                .build();
    }

    public ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponseBuilder()
                .url(project.url())
                .sortOrder(project.sortOrder())
                .buildingId(project.buildingId())
                .facilityType(project.facilityType())
                .shortLabel(project.shortLabel())
                .name(project.name())
                .state(project.state())
                .siteUrl(project.siteUrl())
                .summary(project.summary())
                .yearFrom(project.yearFrom())
                .yearTo(project.yearTo())
                .company(project.company())
                .companyUrl(project.companyUrl())
                .position(project.position())
                .stack(project.stack())
                .build();
    }

    /**
     * Builds the domain project from the path url and a validated request.
     * The request has no url of its own.
     */
    public Project toProject(String url, ProjectRequest request) {
        return new ProjectBuilder()
                .url(url)
                .sortOrder(request.sortOrder())
                .buildingId(request.buildingId())
                .facilityType(request.facilityType())
                .shortLabel(request.shortLabel())
                .name(request.name())
                .state(request.state())
                .siteUrl(request.siteUrl())
                .summary(request.summary())
                .yearFrom(request.yearFrom())
                .yearTo(request.yearTo())
                .company(request.company())
                .companyUrl(request.companyUrl())
                .position(request.position())
                .stack(request.stack())
                .build();
    }
}
