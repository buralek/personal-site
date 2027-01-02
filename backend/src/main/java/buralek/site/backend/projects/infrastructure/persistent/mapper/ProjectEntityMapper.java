package buralek.site.backend.projects.infrastructure.persistent.mapper;

import buralek.site.backend.projects.domain.model.Project;
import buralek.site.backend.projects.domain.model.ProjectBuilder;
import buralek.site.backend.projects.infrastructure.persistent.entity.ProjectEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Maps between a {@code projects} row and the domain model, in both
 * directions. Every column has a matching domain field.
 */
@Component
public class ProjectEntityMapper {

    public Project toDomain(ProjectEntity entity) {
        return new ProjectBuilder()
                .url(entity.getUrl())
                .sortOrder(entity.getSortOrder())
                .buildingId(entity.getBuildingId())
                .facilityType(entity.getFacilityType())
                .shortLabel(entity.getShortLabel())
                .name(entity.getName())
                .state(entity.getState())
                .siteUrl(entity.getSiteUrl())
                .summary(entity.getSummary())
                .yearFrom(entity.getYearFrom())
                .yearTo(entity.getYearTo())
                .company(entity.getCompany())
                .companyUrl(entity.getCompanyUrl())
                .position(entity.getPosition())
                .stack(entity.getStack())
                .build();
    }

    /**
     * Copies {@code stack} into a mutable list: the domain's list is
     * unmodifiable, and Hibernate may copy or rewrite the list it manages.
     */
    public ProjectEntity toEntity(Project project) {
        return ProjectEntity.builder()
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
                .stack(new ArrayList<>(project.stack()))
                .build();
    }
}
