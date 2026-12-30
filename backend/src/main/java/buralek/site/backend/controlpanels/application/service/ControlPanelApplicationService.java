package buralek.site.backend.controlpanels.application.service;

import buralek.site.backend.controlpanels.application.dto.AvailabilityRequest;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.StackRequest;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.application.mapper.ControlPanelMapper;
import buralek.site.backend.controlpanels.domain.service.ControlPanelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The control panel use cases: translates between the wire and the domain.
 */
@Service
@RequiredArgsConstructor
public class ControlPanelApplicationService {

    private final ControlPanelService controlPanelService;
    private final ControlPanelMapper controlPanelMapper;

    public ControlPanelsResponse getPanel() {
        return controlPanelMapper.toControlPanelsResponse(controlPanelService.getPanel());
    }

    public AvailabilityResponse getAvailability() {
        return controlPanelMapper.toAvailabilityResponse(controlPanelService.getAvailability());
    }

    public AvailabilityResponse putAvailability(AvailabilityRequest request) {
        return controlPanelMapper.toAvailabilityResponse(
                controlPanelService.putAvailability(controlPanelMapper.toAvailability(request)));
    }

    public StackResponse getStack() {
        return controlPanelMapper.toStackResponse(controlPanelService.getStack());
    }

    public StackResponse putStack(StackRequest request) {
        return controlPanelMapper.toStackResponse(
                controlPanelService.putStack(controlPanelMapper.toStack(request)));
    }
}
