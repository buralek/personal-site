package buralek.site.backend.projects.application.mapper;

import buralek.site.backend.projects.application.dto.ProjectRequestBuilder;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectResponseBuilder;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.domain.model.ProjectState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectMapperTest {

    private final ProjectMapper projectMapper = new ProjectMapper();

    @Test
    @DisplayName("WHEN calling toProjectResponse, THEN every field is copied")
    void toProjectResponse1() {
        Project project = buildProject("order-entry", 2, 2020);

        ProjectResponse result = projectMapper.toProjectResponse(project);

        assertThat(result).isEqualTo(new ProjectResponseBuilder()
                .url("order-entry")
                .sortOrder(2)
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY · TYPE-X")
                .shortLabel("ORDER-ENTRY")
                .name("order-entry-name")
                .state(ProjectState.LIVE)
                .siteUrl("https://order-entry-site.example.test/")
                .summary("order-entry-summary")
                .yearFrom(2015)
                .yearTo(2020)
                .company("order-entry-company")
                .companyUrl("https://order-entry.example.test/")
                .position("order-entry-position")
                .stack(List.of("Java", "Spring"))
                .build());
    }

    @Test
    @DisplayName("WHEN calling toProjectResponse for a still-running project, THEN yearTo stays null")
    void toProjectResponse2() {
        Project project = buildProject("personal-site", 7, null);

        ProjectResponse result = projectMapper.toProjectResponse(project);

        assertThat(result.yearTo()).isNull();
    }

    @Test
    @DisplayName("WHEN calling toProjectResponse for a company without a website, THEN companyUrl stays null")
    void toProjectResponse3() {
        Project project = new ProjectBuilder()
                .from(buildProject("personal-site", 7, null))
                .companyUrl(null)
                .build();

        ProjectResponse result = projectMapper.toProjectResponse(project);

        assertThat(result.companyUrl()).isNull();
    }

    @Test
    @DisplayName("WHEN calling toProjectResponse for a project on this website, THEN siteUrl stays null")
    void toProjectResponse4() {
        Project project = new ProjectBuilder()
                .from(buildProject("order-entry", 2, 2020))
                .siteUrl(null)
                .build();

        ProjectResponse result = projectMapper.toProjectResponse(project);

        assertThat(result.siteUrl()).isNull();
    }

    @Test
    @DisplayName("WHEN calling toProjectsResponse with several projects, THEN the list order is kept")
    void toProjectsResponse1() {
        List<Project> projects = List.of(
                buildProject("personal-site", 7, null),
                buildProject("order-entry", 2, 2020),
                buildProject("seabed-survey", 6, null));

        ProjectsResponse result = projectMapper.toProjectsResponse(projects);

        assertThat(result.projects())
                .extracting(ProjectResponse::url)
                .containsExactly("personal-site", "order-entry", "seabed-survey");
    }

    @Test
    @DisplayName("WHEN calling toProjectsResponse with no projects, THEN the response holds an empty list")
    void toProjectsResponse2() {
        ProjectsResponse result = projectMapper.toProjectsResponse(List.of());

        assertThat(result.projects()).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling toProject, THEN the path url and every request field reach the domain model")
    void toProject1() {
        Project result = projectMapper.toProject("test-lab", new ProjectRequestBuilder()
                .buildingId("warehouse")
                .facilityType("TEST LAB · TYPE-X")
                .shortLabel("TEST LAB")
                .name("Test Lab")
                .state(ProjectState.ON_RECONSTRUCTION)
                .siteUrl("https://test-lab.example.test/")
                .summary("A test project.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Self")
                .companyUrl("https://self.example.test/")
                .position("Owner")
                .stack(List.of("Java", "Kafka"))
                .sortOrder(0)
                .build());

        assertThat(result).isEqualTo(new ProjectBuilder()
                .url("test-lab")
                .sortOrder(0)
                .buildingId("warehouse")
                .facilityType("TEST LAB · TYPE-X")
                .shortLabel("TEST LAB")
                .name("Test Lab")
                .state(ProjectState.ON_RECONSTRUCTION)
                .siteUrl("https://test-lab.example.test/")
                .summary("A test project.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Self")
                .companyUrl("https://self.example.test/")
                .position("Owner")
                .stack(List.of("Java", "Kafka"))
                .build());
    }

    private static Project buildProject(String url, int sortOrder, Integer yearTo) {
        return new ProjectBuilder()
                .url(url)
                .sortOrder(sortOrder)
                .buildingId(url + "-needle")
                .facilityType(url.toUpperCase() + " · TYPE-X")
                .shortLabel(url.toUpperCase())
                .name(url + "-name")
                .state(ProjectState.LIVE)
                .siteUrl("https://" + url + "-site.example.test/")
                .summary(url + "-summary")
                .yearFrom(2015)
                .yearTo(yearTo)
                .company(url + "-company")
                .companyUrl("https://" + url + ".example.test/")
                .position(url + "-position")
                .stack(List.of("Java", "Spring"))
                .build();
    }
}
