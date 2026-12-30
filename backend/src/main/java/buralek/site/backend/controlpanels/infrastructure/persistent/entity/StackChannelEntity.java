package buralek.site.backend.controlpanels.infrastructure.persistent.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One row of the {@code stack_channels} table: one bar of the equalizer.
 *
 * <p>The entity has no setters. A write replaces every row at once.
 */
@Entity
@Table(name = "stack_channels")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StackChannelEntity {

    /** Display position, from 1. The adapter numbers it from the list order. */
    @Id
    private int sortOrder;

    private String label;

    private int level;
}
