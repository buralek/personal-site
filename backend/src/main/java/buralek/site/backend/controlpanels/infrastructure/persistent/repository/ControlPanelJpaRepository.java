package buralek.site.backend.controlpanels.infrastructure.persistent.repository;

import buralek.site.backend.controlpanels.infrastructure.persistent.entity.ControlPanelEntity;
import org.springframework.data.repository.Repository;

import java.util.Optional;

/**
 * Spring Data access to the {@code control_panels} table.
 *
 * <p>Extends the bare {@link Repository}, so it exposes only the methods the
 * adapter calls.
 */
public interface ControlPanelJpaRepository extends Repository<ControlPanelEntity, Short> {

    Optional<ControlPanelEntity> findById(Short id);

    /**
     * Inserts or replaces the row. The id is assigned, not generated, so
     * Spring Data merges: it reads the row first, then inserts or updates it.
     */
    ControlPanelEntity save(ControlPanelEntity entity);
}
