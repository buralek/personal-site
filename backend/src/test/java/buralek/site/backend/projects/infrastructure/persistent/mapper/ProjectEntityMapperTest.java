package buralek.site.backend.projects.infrastructure.persistent.mapper;

import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.domain.model.ProjectState;
import buralek.site.backend.projects.infrastructure.persistent.entity.ProjectEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProjectEntityMapperTest {

    private final ProjectEntityMapper projectEntityMapper = new ProjectEntityMapper();

    @Test
    @DisplayName("WHEN calling toDomain with a full row, THEN every column reaches the domain model")
    void toDomain1() {
        ProjectEntity entity = ProjectEntity.builder()
                .url("order-entry")
                .sortOrder(2)
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY SPIRE · TYPE-O")
                .shortLabel("ORDER ENTRY SPIRE")
                .name("Order Entry · Mobile Operators")
                .state(ProjectState.ON_RECONSTRUCTION)
                .siteUrl(null)
                .summary("Order intake and provisioning.")
                .yearFrom(2015)
                .yearTo(2020)
                .company("Netcracker")
                .companyUrl("https://www.netcracker.com/")
                .position("Senior Java Engineer")
                .stack(new ArrayList<>(List.of("Java", "Spring")))
                .build();

        Project result = projectEntityMapper.toDomain(entity);

        assertThat(result).isEqualTo(new ProjectBuilder()
                .url("order-entry")
                .sortOrder(2)
                .buildingId("order-entry-needle")
                .facilityType("ORDER-ENTRY SPIRE · TYPE-O")
                .shortLabel("ORDER ENTRY SPIRE")
                .name("Order Entry · Mobile Operators")
                .state(ProjectState.ON_RECONSTRUCTION)
                .siteUrl(null)
                .summary("Order intake and provisioning.")
                .yearFrom(2015)
                .yearTo(2020)
                .company("Netcracker")
                .companyUrl("https://www.netcracker.com/")
                .position("Senior Java Engineer")
                .stack(List.of("Java", "Spring"))
                .build());
    }

    @Test
    @DisplayName("WHEN calling toDomain with a null year_to, THEN the domain model keeps it null")
    void toDomain2() {
        ProjectEntity entity = buildEntity(null, new ArrayList<>(List.of("Java")));

        Project result = projectEntityMapper.toDomain(entity);

        assertThat(result.yearTo()).isNull();
    }

    @Test
    @DisplayName("WHEN calling toDomain, THEN the stack keeps its order and cannot be changed through the domain model")
    void toDomain3() {
        List<String> stack = new ArrayList<>(List.of("Kafka", "Java", "Angular"));
        ProjectEntity entity = buildEntity(2020, stack);

        Project result = projectEntityMapper.toDomain(entity);

        assertThat(result.stack()).containsExactly("Kafka", "Java", "Angular");
        assertThrows(UnsupportedOperationException.class, () -> result.stack().add("Go"));
    }

    @Test
    @DisplayName("WHEN calling toDomain with an empty stack, THEN the domain model holds an empty stack")
    void toDomain4() {
        ProjectEntity entity = buildEntity(2020, new ArrayList<>());

        Project result = projectEntityMapper.toDomain(entity);

        assertThat(result.stack()).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling toDomain with a site_url, THEN it reaches the domain model")
    void toDomain5() {
        Project result = projectEntityMapper.toDomain(buildEntity(2020, new ArrayList<>(List.of("Java"))));

        assertThat(result.siteUrl()).isEqualTo("https://seabed-survey.example.test/");
    }

    // The entity has no equals, so the comparison walks its fields.
    @Test
    @DisplayName("WHEN calling toEntity, THEN every domain field, sort_order, a null year_to and a null company_url included, reaches the row")
    void toEntity1() {
        Project project = new ProjectBuilder()
                .url("personal-site")
                .sortOrder(7)
                .buildingId("main-glass-dome")
                .facilityType("GEODESIC GLASS DOME · TYPE-H")
                .shortLabel("PERSONAL SITE STATION")
                .name("Haarlem Station · Personal Site")
                .state(ProjectState.SHIPPING)
                .siteUrl("https://github.com/buralek/personal-site")
                .summary("My personal site.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Personal")
                .companyUrl(null)
                .position("Senior Software Engineer")
                .stack(List.of("Java", "Angular"))
                .build();

        ProjectEntity result = projectEntityMapper.toEntity(project);

        assertThat(result).usingRecursiveComparison().isEqualTo(ProjectEntity.builder()
                .url("personal-site")
                .sortOrder(7)
                .buildingId("main-glass-dome")
                .facilityType("GEODESIC GLASS DOME · TYPE-H")
                .shortLabel("PERSONAL SITE STATION")
                .name("Haarlem Station · Personal Site")
                .state(ProjectState.SHIPPING)
                .siteUrl("https://github.com/buralek/personal-site")
                .summary("My personal site.")
                .yearFrom(2026)
                .yearTo(null)
                .company("Personal")
                .companyUrl(null)
                .position("Senior Software Engineer")
                .stack(List.of("Java", "Angular"))
                .build());
    }

    @Test
    @DisplayName("WHEN calling toEntity, THEN the row gets its own mutable copy of the stack")
    void toEntity2() {
        Project project = new ProjectBuilder()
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
                .companyUrl("https://www.netcracker.com/")
                .position("Senior Java Engineer")
                .stack(List.of("Java", "Spring"))
                .build();

        ProjectEntity result = projectEntityMapper.toEntity(project);
        result.getStack().add("Kafka");

        assertThat(project.stack()).containsExactly("Java", "Spring");
    }

    private static ProjectEntity buildEntity(Integer yearTo, List<String> stack) {
        return ProjectEntity.builder()
                .url("seabed-survey")
                .sortOrder(6)
                .buildingId("geodesic-survey-vessel")
                .facilityType("SURVEY VESSEL · TYPE-G")
                .shortLabel("SURVEY VESSEL")
                .name("Geotechnical Seabed Survey")
                .state(ProjectState.LIVE)
                .siteUrl("https://seabed-survey.example.test/")
                .summary("Sample management on board.")
                .yearFrom(2019)
                .yearTo(yearTo)
                .company("Fugro")
                .position("Senior Full-stack Engineer")
                .stack(stack)
                .build();
    }
}
