package buralek.site.backend.controlpanels.infrastructure.persistent.entity;

import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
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

/**
 * The one row of the {@code control_panels} table.
 *
 * <p>The entity has no setters. A write replaces the whole row: the adapter
 * builds a new entity with the builder and saves it. Spring Boot's physical
 * naming maps {@code availabilityLevel} to {@code availability_level}, so no
 * field needs a {@code @Column} name.
 */
@Entity
@Table(name = "control_panels")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ControlPanelEntity {

    /** The only id the table allows: the station has one control panel. */
    public static final short PANEL_ID = 1;

    @Id
    private short id;

    @Enumerated(EnumType.STRING)
    private AvailabilityLevel availabilityLevel;

    private int availabilityPercent;
}
