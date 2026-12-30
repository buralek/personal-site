package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.port.AvailabilityRepository;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.ControlPanelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.mapper.ControlPanelEntityMapper;
import buralek.site.backend.controlpanels.infrastructure.persistent.repository.ControlPanelJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements the domain's {@link AvailabilityRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class AvailabilityPersistentRepository implements AvailabilityRepository {

    private final ControlPanelJpaRepository controlPanelJpaRepository;
    private final ControlPanelEntityMapper controlPanelEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public Availability find() {
        return controlPanelJpaRepository.findById(ControlPanelEntity.PANEL_ID)
                .map(controlPanelEntityMapper::toAvailability)
                .orElseThrow(() -> new IllegalStateException(
                        "The control_panels table has no row " + ControlPanelEntity.PANEL_ID));
    }

    /** Writes the panel's one row, whether or not it exists. */
    @Override
    @Transactional
    public Availability save(Availability availability) {
        ControlPanelEntity saved = controlPanelJpaRepository.save(controlPanelEntityMapper.toEntity(availability));
        return controlPanelEntityMapper.toAvailability(saved);
    }
}
