package buralek.site.backend.hobbies.infrastructure.persistent.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One row of the {@code hobbies} table.
 *
 * <p>The entity has no setters. A write replaces the whole row: the adapter
 * builds a new entity with the builder and saves it. No field has a
 * {@code @Column} name, because Spring Boot's physical naming already maps
 * {@code rightAscension} to {@code right_ascension}.
 *
 * <p>Hibernate builds rows through the protected no-arg constructor. Tests
 * build them with {@code HobbyEntity.builder()}, which names every argument.
 */
@Entity
@Table(name = "hobbies")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HobbyEntity {

    @Id
    private String id;

    /** Position in the list readers see. Not unique: ties sort by id. */
    private int sortOrder;

    private String name;

    private String fullName;

    private String myth;

    private String rightAscension;

    /** Apparent magnitude: lower is brighter. */
    private double magnitude;
}
