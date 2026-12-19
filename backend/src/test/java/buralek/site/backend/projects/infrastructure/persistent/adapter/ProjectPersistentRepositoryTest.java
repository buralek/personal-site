package buralek.site.backend.projects.infrastructure.persistent.adapter;

import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.domain.model.ProjectState;
import buralek.site.backend.projects.infrastructure.persistent.entity.ProjectEntity;
import buralek.site.backend.projects.infrastructure.persistent.mapper.ProjectEntityMapper;
import buralek.site.backend.projects.infrastructure.persistent.repository.ProjectJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data method the
// adapter calls and that it maps each row. Whether Postgres sorts or saves as
// expected needs a real database, which a unit test does not start.
@ExtendWith(MockitoExtension.class)
class ProjectPersistentRepositoryTest {

    @Mock
    private ProjectJpaRepository projectJpaRepository;

    @Mock
    private ProjectEntityMapper projectEntityMapper;

    @InjectMocks
    private ProjectPersistentRepository projectPersistentRepository;

    @Test
    @DisplayName("WHEN calling findAll, THEN the query ordered by sort_order and url runs and each row is mapped in the order returned")
    void findAll1() {
        ProjectEntity first = buildEntity("bank-cards-delivery", 1);
        ProjectEntity second = buildEntity("order-entry", 2);
        Project firstProject = buildProject("bank-cards-delivery", 1);
        Project secondProject = buildProject("order-entry", 2);
        when(projectJpaRepository.findAllByOrderBySortOrderAscUrlAsc()).thenReturn(List.of(first, second));
        when(projectEntityMapper.toDomain(first)).thenReturn(firstProject);
        when(projectEntityMapper.toDomain(second)).thenReturn(secondProject);

        List<Project> result = projectPersistentRepository.findAll();

        assertThat(result).containsExactly(firstProject, secondProject);
        verify(projectJpaRepository).findAllByOrderBySortOrderAscUrlAsc();
    }

    @Test
    @DisplayName("WHEN the table holds no rows, THEN an empty list is returned")
    void findAll2() {
        when(projectJpaRepository.findAllByOrderBySortOrderAscUrlAsc()).thenReturn(List.of());

        List<Project> result = projectPersistentRepository.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling findById with a known url, THEN the row is mapped to the domain")
    void findById1() {
        ProjectEntity entity = buildEntity("order-entry", 1);
        Project project = buildProject("order-entry", 1);
        when(projectJpaRepository.findById("order-entry")).thenReturn(Optional.of(entity));
        when(projectEntityMapper.toDomain(entity)).thenReturn(project);

        Optional<Project> result = projectPersistentRepository.findById("order-entry");

        assertThat(result).contains(project);
    }

    @Test
    @DisplayName("WHEN calling findById with an unknown url, THEN an empty Optional is returned")
    void findById2() {
        when(projectJpaRepository.findById("missing")).thenReturn(Optional.empty());

        Optional<Project> result = projectPersistentRepository.findById("missing");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling existsById, THEN Spring Data's answer is returned")
    void existsById1() {
        when(projectJpaRepository.existsById("order-entry")).thenReturn(true);

        boolean result = projectPersistentRepository.existsById("order-entry");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("WHEN calling save, THEN the project is mapped to a row, saved, and the stored row is mapped back")
    void save1() {
        Project project = buildProject("order-entry", 1);
        ProjectEntity entity = buildEntity("order-entry", 1);
        ProjectEntity stored = buildEntity("order-entry", 1);
        Project storedProject = buildProject("order-entry", 1);
        when(projectEntityMapper.toEntity(project)).thenReturn(entity);
        when(projectJpaRepository.save(entity)).thenReturn(stored);
        when(projectEntityMapper.toDomain(stored)).thenReturn(storedProject);

        Project result = projectPersistentRepository.save(project);

        assertThat(result).isSameAs(storedProject);
        verify(projectJpaRepository).save(entity);
    }

    @Test
    @DisplayName("WHEN calling deleteById, THEN Spring Data deletes the url")
    void deleteById1() {
        projectPersistentRepository.deleteById("order-entry");

        verify(projectJpaRepository).deleteById("order-entry");
    }

    private static ProjectEntity buildEntity(String url, int sortOrder) {
        return ProjectEntity.builder()
                .url(url)
                .sortOrder(sortOrder)
                .buildingId("warehouse")
                .facilityType(url.toUpperCase() + " · TYPE-X")
                .shortLabel(url.toUpperCase())
                .name(url + "-name")
                .state(ProjectState.LIVE)
                .summary(url + "-summary")
                .yearFrom(2015)
                .yearTo(2020)
                .company(url + "-company")
                .position(url + "-position")
                .stack(new ArrayList<>(List.of("Java")))
                .build();
    }

    private static Project buildProject(String url, int sortOrder) {
        return new ProjectBuilder()
                .url(url)
                .sortOrder(sortOrder)
                .buildingId("warehouse")
                .facilityType(url.toUpperCase() + " · TYPE-X")
                .shortLabel(url.toUpperCase())
                .name(url + "-name")
                .state(ProjectState.LIVE)
                .summary(url + "-summary")
                .yearFrom(2015)
                .yearTo(2020)
                .company(url + "-company")
                .position(url + "-position")
                .stack(List.of("Java"))
                .build();
    }
}
