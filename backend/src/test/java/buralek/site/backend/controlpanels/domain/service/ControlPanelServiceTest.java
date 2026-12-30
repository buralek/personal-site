package buralek.site.backend.controlpanels.domain.service;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import buralek.site.backend.controlpanels.domain.model.CommitActivity;
import buralek.site.backend.controlpanels.domain.model.CommitActivityBuilder;
import buralek.site.backend.controlpanels.domain.model.ControlPanel;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.model.StationActivityBuilder;
import buralek.site.backend.controlpanels.domain.model.StationState;
import buralek.site.backend.controlpanels.domain.model.StationStateBuilder;
import buralek.site.backend.controlpanels.domain.port.AvailabilityRepository;
import buralek.site.backend.controlpanels.domain.port.StackRepository;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ControlPanelServiceTest {

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private StackRepository stackRepository;

    @Mock
    private StationActivityProvider stationActivityProvider;

    @InjectMocks
    private ControlPanelService controlPanelService;

    @Test
    @DisplayName("WHEN calling getPanel, THEN the panel joins the stored parts and the live readings")
    void getPanel1() {
        Availability availability = buildAvailability(AvailabilityLevel.BUSY, 80);
        Stack stack = buildStack("Java", 100);
        StationActivity activity = buildActivity(384, 384);
        when(availabilityRepository.find()).thenReturn(availability);
        when(stackRepository.find()).thenReturn(stack);
        when(stationActivityProvider.fetch()).thenReturn(Optional.of(activity));

        ControlPanel result = controlPanelService.getPanel();

        assertThat(result.availability()).isEqualTo(availability);
        assertThat(result.stack()).isEqualTo(stack);
        assertThat(result.stationState()).isEqualTo(activity.stationState());
        assertThat(result.commitActivity()).isEqualTo(activity.commitActivity());
    }

    @Test
    @DisplayName("WHEN the live readings have no test report, THEN the panel keeps both test counts null")
    void getPanel2() {
        when(availabilityRepository.find()).thenReturn(buildAvailability(AvailabilityLevel.OPEN, 20));
        when(stackRepository.find()).thenReturn(buildStack("Java", 100));
        when(stationActivityProvider.fetch()).thenReturn(Optional.of(buildActivity(null, null)));

        ControlPanel result = controlPanelService.getPanel();

        assertThat(result.stationState().testsPassing()).isNull();
        assertThat(result.stationState().testsTotal()).isNull();
    }

    @Test
    @DisplayName("WHEN the live readings throw, THEN their exception passes through and no stored part is read")
    void getPanel3() {
        IllegalStateException failure = new IllegalStateException("GitHub is down");
        when(stationActivityProvider.fetch()).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> controlPanelService.getPanel());

        assertThat(thrown).isSameAs(failure);
        verifyNoInteractions(availabilityRepository, stackRepository);
    }

    @Test
    @DisplayName("WHEN a stored part fails, THEN its exception passes through")
    void getPanel4() {
        IllegalStateException failure = new IllegalStateException("No control panel row");
        when(stationActivityProvider.fetch()).thenReturn(Optional.of(buildActivity(384, 384)));
        when(availabilityRepository.find()).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> controlPanelService.getPanel());

        assertThat(thrown).isSameAs(failure);
    }

    @Test
    @DisplayName("WHEN the live readings cannot be read, THEN both are null and the stored parts still show")
    void getPanel5() {
        Availability availability = buildAvailability(AvailabilityLevel.BUSY, 80);
        Stack stack = buildStack("Java", 100);
        when(availabilityRepository.find()).thenReturn(availability);
        when(stackRepository.find()).thenReturn(stack);
        when(stationActivityProvider.fetch()).thenReturn(Optional.empty());

        ControlPanel result = controlPanelService.getPanel();

        assertThat(result.stationState()).isNull();
        assertThat(result.commitActivity()).isNull();
        assertThat(result.availability()).isEqualTo(availability);
        assertThat(result.stack()).isEqualTo(stack);
    }

    @Test
    @DisplayName("WHEN calling getAvailability, THEN the stored availability is returned and GitHub is not read")
    void getAvailability1() {
        Availability availability = buildAvailability(AvailabilityLevel.SOON, 50);
        when(availabilityRepository.find()).thenReturn(availability);

        Availability result = controlPanelService.getAvailability();

        assertThat(result).isEqualTo(availability);
        verifyNoInteractions(stationActivityProvider);
    }

    @Test
    @DisplayName("WHEN calling putAvailability, THEN it saves through the port and returns the stored availability")
    void putAvailability1() {
        Availability requested = buildAvailability(AvailabilityLevel.OPEN, 20);
        Availability stored = buildAvailability(AvailabilityLevel.OPEN, 20);
        when(availabilityRepository.save(requested)).thenReturn(stored);

        Availability result = controlPanelService.putAvailability(requested);

        assertThat(result).isSameAs(stored);
        verify(availabilityRepository).save(requested);
        verifyNoInteractions(stationActivityProvider);
    }

    @Test
    @DisplayName("WHEN calling getStack, THEN the stored stack is returned and GitHub is not read")
    void getStack1() {
        Stack stack = buildStack("Java", 100);
        when(stackRepository.find()).thenReturn(stack);

        Stack result = controlPanelService.getStack();

        assertThat(result).isEqualTo(stack);
        verifyNoInteractions(stationActivityProvider);
    }

    @Test
    @DisplayName("WHEN calling putStack, THEN it replaces every channel through the port and returns the stored stack")
    void putStack1() {
        Stack requested = buildStack("Kotlin", 40);
        Stack stored = buildStack("Kotlin", 40);
        when(stackRepository.replaceAll(requested)).thenReturn(stored);

        Stack result = controlPanelService.putStack(requested);

        assertThat(result).isSameAs(stored);
        verify(stackRepository).replaceAll(requested);
        verifyNoInteractions(stationActivityProvider);
    }

    private Availability buildAvailability(AvailabilityLevel level, int percent) {
        return new AvailabilityBuilder().level(level).percent(percent).build();
    }

    private Stack buildStack(String label, int level) {
        return new StackBuilder()
                .channels(List.of(new StackChannelBuilder().label(label).level(level).build()))
                .build();
    }

    private StationActivity buildActivity(Integer testsPassing, Integer testsTotal) {
        StationState state = new StationStateBuilder()
                .project("personal-site")
                .branch("main")
                .commitsThisWeek(12)
                .testsPassing(testsPassing)
                .testsTotal(testsTotal)
                .status("succeeded")
                .build();
        CommitActivity activity = new CommitActivityBuilder()
                .total(42)
                .heatmap(List.of(0.1, 0.5, 1.0))
                .build();
        return new StationActivityBuilder().stationState(state).commitActivity(activity).build();
    }
}
