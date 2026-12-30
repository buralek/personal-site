package buralek.site.backend.controlpanels.application.mapper;

import buralek.site.backend.controlpanels.application.dto.AvailabilityRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.AvailabilityResponse;
import buralek.site.backend.controlpanels.application.dto.ControlPanelsResponse;
import buralek.site.backend.controlpanels.application.dto.StackChannelRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.StackChannelResponseBuilder;
import buralek.site.backend.controlpanels.application.dto.StackRequestBuilder;
import buralek.site.backend.controlpanels.application.dto.StackResponse;
import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import buralek.site.backend.controlpanels.domain.model.CommitActivityBuilder;
import buralek.site.backend.controlpanels.domain.model.ControlPanel;
import buralek.site.backend.controlpanels.domain.model.ControlPanelBuilder;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.domain.model.StationStateBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ControlPanelMapperTest {

    private final ControlPanelMapper mapper = new ControlPanelMapper();

    @Test
    @DisplayName("WHEN mapping the panel, THEN all four instruments carry every field")
    void toControlPanelsResponse1() {
        ControlPanelsResponse result = mapper.toControlPanelsResponse(buildPanel(382, 384));

        assertThat(result.availability().level()).isEqualTo(AvailabilityLevel.BUSY);
        assertThat(result.availability().percent()).isEqualTo(80);
        assertThat(result.stationState().project()).isEqualTo("personal-site");
        assertThat(result.stationState().branch()).isEqualTo("main");
        assertThat(result.stationState().commitsThisWeek()).isEqualTo(12);
        assertThat(result.stationState().testsPassing()).isEqualTo(382);
        assertThat(result.stationState().testsTotal()).isEqualTo(384);
        assertThat(result.stationState().status()).isEqualTo("succeeded");
        assertThat(result.commitActivity().total()).isEqualTo(42);
        assertThat(result.commitActivity().heatmap()).containsExactly(0.1, 0.5, 1.0);
        assertThat(result.stack().channels()).extracting("label").containsExactly("AI engineering", "Java");
    }

    @Test
    @DisplayName("WHEN the panel has no test counts, THEN both stay null")
    void toControlPanelsResponse2() {
        ControlPanelsResponse result = mapper.toControlPanelsResponse(buildPanel(null, null));

        assertThat(result.stationState().testsPassing()).isNull();
        assertThat(result.stationState().testsTotal()).isNull();
    }

    @Test
    @DisplayName("WHEN GitHub could not be read, THEN both GitHub parts stay null and the stored parts map")
    void toControlPanelsResponse3() {
        ControlPanel panel = new ControlPanelBuilder()
                .availability(new AvailabilityBuilder().level(AvailabilityLevel.BUSY).percent(80).build())
                .stationState(null)
                .commitActivity(null)
                .stack(buildStack())
                .build();

        ControlPanelsResponse result = mapper.toControlPanelsResponse(panel);

        assertThat(result.stationState()).isNull();
        assertThat(result.commitActivity()).isNull();
        assertThat(result.availability().percent()).isEqualTo(80);
        assertThat(result.stack().channels()).hasSize(2);
    }

    @Test
    @DisplayName("WHEN mapping a stack to the wire, THEN the channels keep their order")
    void toStackResponse1() {
        StackResponse result = mapper.toStackResponse(buildStack());

        assertThat(result.channels()).containsExactly(
                new StackChannelResponseBuilder().label("AI engineering").level(70).build(),
                new StackChannelResponseBuilder().label("Java").level(100).build());
    }

    @Test
    @DisplayName("WHEN mapping an availability to the wire, THEN level and percent carry over")
    void toAvailabilityResponse1() {
        AvailabilityResponse result = mapper.toAvailabilityResponse(
                new AvailabilityBuilder().level(AvailabilityLevel.SOON).percent(50).build());

        assertThat(result.level()).isEqualTo(AvailabilityLevel.SOON);
        assertThat(result.percent()).isEqualTo(50);
    }

    @Test
    @DisplayName("WHEN mapping an availability request, THEN the domain availability carries both fields")
    void toAvailability1() {
        Availability result = mapper.toAvailability(
                new AvailabilityRequestBuilder().level(AvailabilityLevel.OPEN).percent(20).build());

        assertThat(result).isEqualTo(new AvailabilityBuilder().level(AvailabilityLevel.OPEN).percent(20).build());
    }

    @Test
    @DisplayName("WHEN mapping a stack request, THEN the domain stack keeps the request's order")
    void toStack1() {
        Stack result = mapper.toStack(new StackRequestBuilder()
                .channels(List.of(
                        new StackChannelRequestBuilder().label("Kotlin").level(40).build(),
                        new StackChannelRequestBuilder().label("Java").level(90).build()))
                .build());

        assertThat(result.channels()).containsExactly(
                new StackChannelBuilder().label("Kotlin").level(40).build(),
                new StackChannelBuilder().label("Java").level(90).build());
    }

    private static ControlPanel buildPanel(Integer testsPassing, Integer testsTotal) {
        return new ControlPanelBuilder()
                .availability(new AvailabilityBuilder().level(AvailabilityLevel.BUSY).percent(80).build())
                .stationState(new StationStateBuilder()
                        .project("personal-site")
                        .branch("main")
                        .commitsThisWeek(12)
                        .testsPassing(testsPassing)
                        .testsTotal(testsTotal)
                        .status("succeeded")
                        .build())
                .commitActivity(new CommitActivityBuilder().total(42).heatmap(List.of(0.1, 0.5, 1.0)).build())
                .stack(buildStack())
                .build();
    }

    private static Stack buildStack() {
        return new StackBuilder()
                .channels(List.of(
                        new StackChannelBuilder().label("AI engineering").level(70).build(),
                        new StackChannelBuilder().label("Java").level(100).build()))
                .build();
    }
}
