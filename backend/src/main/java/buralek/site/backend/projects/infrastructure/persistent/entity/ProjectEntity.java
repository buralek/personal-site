package buralek.site.backend.projects.infrastructure.persistent.entity;

import buralek.site.backend.projects.domain.model.ProjectState;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

/**
 * One row of the {@code projects} table.
 *
 * <p>The entity has no setters. A write replaces the whole row: the adapter
 * builds a new entity with the builder and saves it. No field has a
 * {@code @Column} name, because Spring Boot's physical naming already maps
 * {@code buildingId} to {@code building_id}.
 *
 * <p>Hibernate builds rows through the protected no-arg constructor. Tests
 * build them with {@code ProjectEntity.builder()}, which names every argument.
 */
@Entity
@Table(name = "projects")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProjectEntity {

    /** Stable key and the path segment clients reach the project at. */
    @Id
    private String url;

    /** Position in the list readers see. Not unique: ties sort by url. */
    private int sortOrder;

    private String buildingId;

    private String facilityType;

    private String shortLabel;

    private String name;

    @Enumerated(EnumType.STRING)
    private ProjectState state;

    /** {@code null} while the project lives on this website. */
    private String siteUrl;

    private String summary;

    private int yearFrom;

    /** {@code null} while the project still runs. */
    private Integer yearTo;

    private String company;

    /** {@code null} when the company has no website. */
    private String companyUrl;

    /** The role held. The order column is {@code sort_order} to avoid this name. */
    private String position;

    /** A Postgres {@code text[]} column, in display order. */
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<String> stack;
}
