package buralek.site.backend.controlpanels.application.service;

import buralek.site.backend.controlpanels.application.dto.AvailabilityRequest;
import buralek.site.backend.controlpanels.application.dto.AvailabilityRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.StackChannelRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.StackRequest;
import buralek.site.backend.controlpanels.application.dto.StackRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.application.dto.StackResponseBuilder;
import buralek.site.backend.controlpanels.application.mapper.ControlPanelMapper;
import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import buralek.site.backend.controlpanels.domain.model.ControlPanel;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.service.ControlPanelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ControlPanelApplicationServiceTest {

    @Mock
    private ControlPanelService controlPanelService;

    @Mock
    private ControlPanelMapper controlPanelMapper;

    @InjectMocks
    private ControlPanelApplicationService controlPanelApplicationService;

    @Test
    @DisplayName("WHEN calling getPanel, THEN the domain panel is mapped and returned")
    void getPanel1() {
        ControlPanel panel = mock(ControlPanel.class);
        ControlPanelsResponse response = mock(ControlPanelsResponse.class);
        when(controlPanelService.getPanel()).thenReturn(panel);
        when(controlPanelMapper.toControlPanelsResponse(panel)).thenReturn(response);

        ControlPanelsResponse result = controlPanelApplicationService.getPanel();

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling getAvailability, THEN the stored availability is mapped and returned")
    void getAvailability1() {
        Availability availability = buildAvailability();
        AvailabilityResponse response = buildAvailabilityResponse();
        when(controlPanelService.getAvailability()).thenReturn(availability);
        when(controlPanelMapper.toAvailabilityResponse(availability)).thenReturn(response);

        AvailabilityResponse result = controlPanelApplicationService.getAvailability();

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling putAvailability, THEN the request is mapped, stored, and the stored availability returned")
    void putAvailability1() {
        AvailabilityRequest request = new AvailabilityRequestBuilder().level(AvailabilityLevel.OPEN).percent(20).build();
        Availability requested = buildAvailability();
        Availability stored = buildAvailability();
        AvailabilityResponse response = buildAvailabilityResponse();
        when(controlPanelMapper.toAvailability(request)).thenReturn(requested);
        when(controlPanelService.putAvailability(requested)).thenReturn(stored);
        when(controlPanelMapper.toAvailabilityResponse(stored)).thenReturn(response);

        AvailabilityResponse result = controlPanelApplicationService.putAvailability(request);

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling getStack, THEN the stored stack is mapped and returned")
    void getStack1() {
        Stack stack = buildStack();
        StackResponse response = buildStackResponse();
        when(controlPanelService.getStack()).thenReturn(stack);
        when(controlPanelMapper.toStackResponse(stack)).thenReturn(response);

        StackResponse result = controlPanelApplicationService.getStack();

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("WHEN calling putStack, THEN the request is mapped, stored, and the stored stack returned")
    void putStack1() {
        StackRequest request = new StackRequestBuilder()
                .channels(List.of(new StackChannelRequestBuilder().label("Java").level(90).build()))
                .build();
        Stack requested = buildStack();
        Stack stored = buildStack();
        StackResponse response = buildStackResponse();
        when(controlPanelMapper.toStack(request)).thenReturn(requested);
        when(controlPanelService.putStack(requested)).thenReturn(stored);
        when(controlPanelMapper.toStackResponse(stored)).thenReturn(response);

        StackResponse result = controlPanelApplicationService.putStack(request);

        assertThat(result).isSameAs(response);
    }

    private static Availability buildAvailability() {
        return new AvailabilityBuilder().level(AvailabilityLevel.OPEN).percent(20).build();
    }

    private static AvailabilityResponse buildAvailabilityResponse() {
        return new AvailabilityResponseBuilder().level(AvailabilityLevel.OPEN).percent(20).build();
    }

    private static Stack buildStack() {
        return new StackBuilder().channels(List.of()).build();
    }

    private static StackResponse buildStackResponse() {
        return new StackResponseBuilder().channels(List.of()).build();
    }
}
