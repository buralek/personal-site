package buralek.site.backend.projects.application.service;

import buralek.site.backend.projects.application.dto.ProjectRequest;
import buralek.site.backend.projects.application.dto.ProjectRequestBuilder;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectResponseBuilder;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.application.dto.ProjectsResponseBuilder;
import buralek.site.backend.projects.application.dto.SavedProjectResult;
import buralek.site.backend.projects.application.mapper.ProjectMapper;
import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.domain.model.ProjectState;
import buralek.site.backend.projects.domain.model.SavedProjectBuilder;
import buralek.site.backend.projects.domain.service.ProjectService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectApplicationServiceTest {

    @Mock
    private ProjectService projectService;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectApplicationService projectApplicationService;

    @Test
    @DisplayName("WHEN calling getProjects, THEN the domain projects are mapped and the response is returned")
    void getProjects1() {
        List<Project> projects = List.of(buildProject());
        ProjectsResponse response = new ProjectsResponseBuilder().projects(List.of()).build();
        when(projectService.getProjects()).thenReturn(projects);
        when(projectMapper.toProjectsResponse(projects)).thenReturn(response);

        ProjectsResponse result = projectApplicationService.getProjects();

        assertThat(result).isSameAs(response);
        verify(projectMapper).toProjectsResponse(projects);
    }

    @Test
    @DisplayName("WHEN calling getProject, THEN the domain project is mapped and the response is returned")
    void getProject1() {
        Project project = buildProject();
        ProjectResponse response = buildProjectResponse();
        when(projectService.getProject("order-entry")).thenReturn(project);
        when(projectMapper.toProjectResponse(project)).thenReturn(response);

        ProjectResponse result = projectApplicationService.getProject("order-entry");

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling putProject, THEN the path url and request reach the domain and the created flag comes back")
    void putProject1() {
        ProjectRequest request = buildProjectRequest();
        Project project = buildProject();
        ProjectResponse response = buildProjectResponse();
        when(projectMapper.toProject("order-entry", request)).thenReturn(project);
        when(projectService.putProject(project))
                .thenReturn(new SavedProjectBuilder().project(project).created(true).build());
        when(projectMapper.toProjectResponse(project)).thenReturn(response);

        SavedProjectResult result = projectApplicationService.putProject("order-entry", request);

        assertThat(result.project()).isSameAs(response);
        assertThat(result.created()).isTrue();
    }

    @Test
    @DisplayName("WHEN putProject replaces a project, THEN the result says it was not created")
    void putProject2() {
        ProjectRequest request = buildProjectRequest();
        Project project = buildProject();
        when(projectMapper.toProject("order-entry", request)).thenReturn(project);
        when(projectService.putProject(project))
                .thenReturn(new SavedProjectBuilder().project(project).created(false).build());
        when(projectMapper.toProjectResponse(project)).thenReturn(buildProjectResponse());

        SavedProjectResult result = projectApplicationService.putProject("order-entry", request);

        assertThat(result.created()).isFalse();
    }

    @Test
    @DisplayName("WHEN calling deleteProject, THEN the domain deletes the url")
    void deleteProject1() {
        projectApplicationService.deleteProject("order-entry");

        verify(projectService).deleteProject("order-entry");
    }

    private static Project buildProject() {
        return new ProjectBuilder()
                .url("order-entry")
                .sortOrder(2)
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY SPIRE · TYPE-O")
                .shortLabel("ORDER ENTRY SPIRE")
                .name("Order Entry")
                .state(ProjectState.LIVE)
                .summary("Order intake.")
                .yearFrom(2015)
                .yearTo(2020)
                .company("Netcracker")
                .position("Senior Java Engineer")
                .stack(List.of("Java"))
                .build();
    }

    private static ProjectRequest buildProjectRequest() {
        return new ProjectRequestBuilder()
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY SPIRE · TYPE-O")
                .shortLabel("ORDER ENTRY SPIRE")
                .name("Order Entry")
                .state(ProjectState.LIVE)
                .summary("Order intake.")
                .yearFrom(2015)
                .yearTo(2020)
                .company("Netcracker")
                .position("Senior Java Engineer")
                .stack(List.of("Java"))
                .sortOrder(2)
                .build();
    }

    private static ProjectResponse buildProjectResponse() {
        return new ProjectResponseBuilder()
                .url("order-entry")
                .sortOrder(2)
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY SPIRE · TYPE-O")
                .shortLabel("ORDER ENTRY SPIRE")
                .name("Order Entry")
                .state(ProjectState.LIVE)
                .summary("Order intake.")
                .yearFrom(2015)
                .yearTo(2020)
                .company("Netcracker")
                .position("Senior Java Engineer")
                .stack(List.of("Java"))
                .build();
    }
}
