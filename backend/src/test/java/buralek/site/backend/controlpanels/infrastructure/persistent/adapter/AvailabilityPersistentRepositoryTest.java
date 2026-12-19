package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.ControlPanelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.mapper.ControlPanelEntityMapper;
import buralek.site.backend.controlpanels.infrastructure.persistent.repository.ControlPanelJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data method the
// adapter calls and how it maps the row. BackendApplicationTests checks the
// entity against the real table.
@ExtendWith(MockitoExtension.class)
class AvailabilityPersistentRepositoryTest {

    @Mock
    private ControlPanelJpaRepository controlPanelJpaRepository;

    @Mock
    private ControlPanelEntityMapper controlPanelEntityMapper;

    @InjectMocks
    private AvailabilityPersistentRepository availabilityPersistentRepository;

    @Test
    @DisplayName("WHEN calling find and the panel row exists, THEN row 1 is read and mapped")
    void find1() {
        ControlPanelEntity row = buildRow(AvailabilityLevel.BUSY, 80);
        Availability availability = buildAvailability(AvailabilityLevel.BUSY, 80);
        when(controlPanelJpaRepository.findById(ControlPanelEntity.PANEL_ID)).thenReturn(Optional.of(row));
        when(controlPanelEntityMapper.toAvailability(row)).thenReturn(availability);

        Availability result = availabilityPersistentRepository.find();

        assertThat(result).isEqualTo(availability);
    }

    @Test
    @DisplayName("WHEN calling find and the panel row is missing, THEN IllegalStateException is thrown")
    void find2() {
        when(controlPanelJpaRepository.findById(ControlPanelEntity.PANEL_ID)).thenReturn(Optional.empty());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> availabilityPersistentRepository.find());

        assertThat(thrown).hasMessageContaining("control_panels");
    }

    @Test
    @DisplayName("WHEN calling save, THEN the mapped row is saved and the stored row is returned as availability")
    void save1() {
        Availability requested = buildAvailability(AvailabilityLevel.OPEN, 20);
        Availability stored = buildAvailability(AvailabilityLevel.OPEN, 20);
        ControlPanelEntity row = buildRow(AvailabilityLevel.OPEN, 20);
        ControlPanelEntity savedRow = buildRow(AvailabilityLevel.OPEN, 20);
        when(controlPanelEntityMapper.toEntity(requested)).thenReturn(row);
        when(controlPanelJpaRepository.save(row)).thenReturn(savedRow);
        when(controlPanelEntityMapper.toAvailability(savedRow)).thenReturn(stored);

        Availability result = availabilityPersistentRepository.save(requested);

        assertThat(result).isSameAs(stored);
        verify(controlPanelJpaRepository).save(row);
    }

    private ControlPanelEntity buildRow(AvailabilityLevel level, int percent) {
        return ControlPanelEntity.builder()
                .id(ControlPanelEntity.PANEL_ID)
                .availabilityLevel(level)
                .availabilityPercent(percent)
                .build();
    }

    private Availability buildAvailability(AvailabilityLevel level, int percent) {
        return new AvailabilityBuilder().level(level).percent(percent).build();
    }
}
