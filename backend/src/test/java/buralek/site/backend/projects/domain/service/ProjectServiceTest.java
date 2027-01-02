package buralek.site.backend.projects.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.domain.model.ProjectState;
import buralek.site.backend.projects.domain.model.SavedProject;
import buralek.site.backend.projects.domain.port.ProjectRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    @DisplayName("WHEN calling getProjects, THEN every project from the port is returned in the port's order")
    void getProjects1() {
        List<Project> projects = List.of(
                buildProject("order-entry", 2, ProjectState.LIVE, 2020),
                buildProject("cards-vault", 1, ProjectState.ON_RECONSTRUCTION, 2019));
        when(projectRepository.findAll()).thenReturn(projects);

        List<Project> result = projectService.getProjects();

        assertThat(result).containsExactlyElementsOf(projects);
    }

    @Test
    @DisplayName("WHEN the port holds no projects, THEN an empty list is returned")
    void getProjects2() {
        when(projectRepository.findAll()).thenReturn(List.of());

        List<Project> result = projectService.getProjects();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling getProject with a known url, THEN that project is returned")
    void getProject1() {
        Project project = buildProject("order-entry", 1, ProjectState.LIVE, 2020);
        when(projectRepository.findById("order-entry")).thenReturn(Optional.of(project));

        Project result = projectService.getProject("order-entry");

        assertThat(result).isEqualTo(project);
    }

    @Test
    @DisplayName("WHEN getProject finds a still-running project, THEN its yearTo stays null")
    void getProject2() {
        Project project = buildProject("main-glass-dome", 1, ProjectState.SHIPPING, null);
        when(projectRepository.findById("main-glass-dome")).thenReturn(Optional.of(project));

        Project result = projectService.getProject("main-glass-dome");

        assertThat(result.yearTo()).isNull();
    }

    @Test
    @DisplayName("WHEN calling getProject with an unknown url, THEN ResourceNotFoundException names the project and the url")
    void getProject3() {
        when(projectRepository.findById("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> projectService.getProject("missing"));

        assertThat(exception.getResourceType()).isEqualTo("project");
        assertThat(exception.getResourceId()).isEqualTo("missing");
    }

    @Test
    @DisplayName("WHEN calling putProject with a new url, THEN the project is saved and reported as created")
    void putProject1() {
        Project project = buildProject("test-lab", 0, ProjectState.ON_RECONSTRUCTION, null);
        when(projectRepository.existsById("test-lab")).thenReturn(false);
        when(projectRepository.save(project)).thenReturn(project);

        SavedProject result = projectService.putProject(project);

        assertThat(result.project()).isEqualTo(project);
        assertThat(result.created()).isTrue();
        verify(projectRepository).save(project);
    }

    @Test
    @DisplayName("WHEN calling putProject with an existing url, THEN the project is saved and reported as replaced")
    void putProject2() {
        Project project = buildProject("order-entry", 1, ProjectState.LIVE, 2020);
        when(projectRepository.existsById("order-entry")).thenReturn(true);
        when(projectRepository.save(project)).thenReturn(project);

        SavedProject result = projectService.putProject(project);

        assertThat(result.created()).isFalse();
        verify(projectRepository).save(project);
    }

    @Test
    @DisplayName("WHEN the port returns a stored project that differs from the input, THEN the stored one is returned")
    void putProject3() {
        Project project = buildProject("order-entry", 1, ProjectState.LIVE, 2020);
        Project stored = buildProject("order-entry", 4, ProjectState.ON_RECONSTRUCTION, 2021);
        when(projectRepository.existsById("order-entry")).thenReturn(true);
        when(projectRepository.save(project)).thenReturn(stored);

        SavedProject result = projectService.putProject(project);

        assertThat(result.project()).isEqualTo(stored);
    }

    @Test
    @DisplayName("WHEN calling deleteProject with a known url, THEN the port deletes it")
    void deleteProject1() {
        projectService.deleteProject("order-entry");

        verify(projectRepository).deleteById("order-entry");
    }

    @Test
    @DisplayName("WHEN calling deleteProject with an unknown url, THEN no exception and no existence check, only the delete")
    void deleteProject2() {
        projectService.deleteProject("missing");

        verify(projectRepository).deleteById("missing");
        verifyNoMoreInteractions(projectRepository);
    }

    private static Project buildProject(String url, int sortOrder, ProjectState state, Integer yearTo) {
        return new ProjectBuilder()
                .url(url)
                .sortOrder(sortOrder)
                .buildingId("warehouse")
                .facilityType(url.toUpperCase() + " · TYPE-X")
                .shortLabel(url.toUpperCase())
                .name(url + "-name")
                .state(state)
                .summary(url + "-summary")
                .yearFrom(2015)
                .yearTo(yearTo)
                .company(url + "-company")
                .position(url + "-position")
                .stack(List.of("Java", "Spring"))
                .build();
    }
}
