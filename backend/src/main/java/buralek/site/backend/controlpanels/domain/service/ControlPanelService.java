package buralek.site.backend.controlpanels.domain.service;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.ControlPanel;
import buralek.site.backend.controlpanels.domain.model.ControlPanelBuilder;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StationActivity;
import buralek.site.backend.controlpanels.domain.port.AvailabilityRepository;
import buralek.site.backend.controlpanels.domain.port.StackRepository;
import buralek.site.backend.controlpanels.domain.port.StationActivityProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Serves the station's control panel and stores its two writable parts.
 *
 * <p>The panel joins three sources: availability and stack are stored, and
 * station state and commit activity come live from GitHub. When GitHub cannot
 * be read, the two live readings are {@code null} and the stored ones still
 * show. A failure of a stored part fails the whole panel. The part reads never
 * touch GitHub.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ControlPanelService {

    private final AvailabilityRepository availabilityRepository;
    private final StackRepository stackRepository;
    private final StationActivityProvider stationActivityProvider;

    public ControlPanel getPanel() {
        Optional<StationActivity> activity = stationActivityProvider.fetch();
        return new ControlPanelBuilder()
                .availability(availabilityRepository.find())
                .stationState(activity.map(StationActivity::stationState).orElse(null))
                .commitActivity(activity.map(StationActivity::commitActivity).orElse(null))
                .stack(stackRepository.find())
                .build();
    }

    public Availability getAvailability() {
        return availabilityRepository.find();
    }

    public Availability putAvailability(Availability availability) {
        Availability saved = availabilityRepository.save(availability);
        log.info("Replaced availability with [{}] at [{}]%", saved.level(), saved.percent());
        return saved;
    }

    public Stack getStack() {
        return stackRepository.find();
    }

    public Stack putStack(Stack stack) {
        Stack saved = stackRepository.replaceAll(stack);
        log.info("Replaced the stack with [{}] channels", saved.channels().size());
        return saved;
    }
}
