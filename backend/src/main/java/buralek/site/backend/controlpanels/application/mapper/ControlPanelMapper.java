package buralek.site.backend.controlpanels.application.mapper;

import buralek.site.backend.controlpanels.application.dto.AvailabilityRequest;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.CommitActivityResponse;
import buralek.site.backend.controlpanels.application.dto.CommitActivityResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StackChannelResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StackRequest;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.application.dto.StackResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StationStateResponse;
import buralek.site.backend.controlpanels.application.dto.StationStateResponseBuilder;
import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.CommitActivity;
import buralek.site.backend.controlpanels.domain.model.ControlPanel;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.domain.model.StationState;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Maps the control panel between the wire and the domain model, in both
 * directions.
 */
@Service
public class ControlPanelMapper {

    public ControlPanelsResponse toControlPanelsResponse(ControlPanel panel) {
        return new ControlPanelsResponseBuilder()
                .availability(toAvailabilityResponse(panel.availability()))
                .stationState(toStationStateResponse(panel.stationState()))
                .commitActivity(toCommitActivityResponse(panel.commitActivity()))
                .stack(toStackResponse(panel.stack()))
                .build();
    }

    public AvailabilityResponse toAvailabilityResponse(Availability availability) {
        return new AvailabilityResponseBuilder()
                .level(availability.level())
                .percent(availability.percent())
                .build();
    }

    /** Keeps the channel order: clients draw the bars in it. */
    public StackResponse toStackResponse(Stack stack) {
        return new StackResponseBuilder()
                .channels(stack.channels().stream()
                        .map(channel -> new StackChannelResponseBuilder()
                                .label(channel.label())
                                .level(channel.level())
                                .build())
                        .toList())
                .build();
    }

    /** The request has passed validation, so both fields are present. */
    public Availability toAvailability(AvailabilityRequest request) {
        return new AvailabilityBuilder()
                .level(request.level())
                .percent(request.percent())
                .build();
    }

    /** Keeps the channel order: it becomes the display order. */
    public Stack toStack(StackRequest request) {
        return new StackBuilder()
                .channels(request.channels().stream()
                        .map(channel -> new StackChannelBuilder()
                                .label(channel.label())
                                .level(channel.level())
                                .build())
                        .toList())
                .build();
    }

    /** A missing reading stays missing: GitHub could not be read. */
    private @Nullable StationStateResponse toStationStateResponse(@Nullable StationState state) {
        if (state == null) {
            return null;
        }
        return new StationStateResponseBuilder()
                .project(state.project())
                .branch(state.branch())
                .commitsThisWeek(state.commitsThisWeek())
                .testsPassing(state.testsPassing())
                .testsTotal(state.testsTotal())
                .status(state.status())
                .build();
    }

    /** A missing reading stays missing: GitHub could not be read. */
    private @Nullable CommitActivityResponse toCommitActivityResponse(@Nullable CommitActivity activity) {
        if (activity == null) {
            return null;
        }
        return new CommitActivityResponseBuilder()
                .total(activity.total())
                .heatmap(activity.heatmap())
                .build();
    }
}
