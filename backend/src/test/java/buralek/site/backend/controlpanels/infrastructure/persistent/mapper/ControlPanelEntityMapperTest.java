package buralek.site.backend.controlpanels.infrastructure.persistent.mapper;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.AvailabilityLevel;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannel;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.ControlPanelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.StackChannelEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ControlPanelEntityMapperTest {

    private final ControlPanelEntityMapper mapper = new ControlPanelEntityMapper();

    @Test
    @DisplayName("WHEN mapping the panel row to the domain, THEN its two availability columns become the availability")
    void toAvailability1() {
        ControlPanelEntity entity = ControlPanelEntity.builder()
                .id(ControlPanelEntity.PANEL_ID)
                .availabilityLevel(AvailabilityLevel.BUSY)
                .availabilityPercent(80)
                .build();

        Availability result = mapper.toAvailability(entity);

        assertThat(result.level()).isEqualTo(AvailabilityLevel.BUSY);
        assertThat(result.percent()).isEqualTo(80);
    }

    @Test
    @DisplayName("WHEN mapping an availability to a row, THEN the row is the panel's one row with both columns set")
    void toEntity1() {
        Availability availability = new AvailabilityBuilder().level(AvailabilityLevel.OPEN).percent(20).build();

        ControlPanelEntity result = mapper.toEntity(availability);

        assertThat(result.getId()).isEqualTo(ControlPanelEntity.PANEL_ID);
        assertThat(result.getAvailabilityLevel()).isEqualTo(AvailabilityLevel.OPEN);
        assertThat(result.getAvailabilityPercent()).isEqualTo(20);
    }

    @Test
    @DisplayName("WHEN mapping channel rows to the domain, THEN the stack keeps their order and drops the sort order")
    void toStack1() {
        List<StackChannelEntity> rows = List.of(
                buildRow(1, "AI engineering", 70),
                buildRow(2, "Java", 100),
                buildRow(3, "Spring", 80));

        Stack result = mapper.toStack(rows);

        assertThat(result.channels()).containsExactly(
                buildChannel("AI engineering", 70),
                buildChannel("Java", 100),
                buildChannel("Spring", 80));
    }

    @Test
    @DisplayName("WHEN mapping no channel rows, THEN the stack is empty")
    void toStack2() {
        Stack result = mapper.toStack(List.of());

        assertThat(result.channels()).isEmpty();
    }

    @Test
    @DisplayName("WHEN mapping a stack to rows, THEN each row keeps its channel and sort_order counts 1, 2, 3 from the list position")
    void toEntities1() {
        Stack stack = new StackBuilder()
                .channels(List.of(
                        buildChannel("Kotlin", 40),
                        buildChannel("Java", 90),
                        buildChannel("Angular", 60)))
                .build();

        List<StackChannelEntity> result = mapper.toEntities(stack);

        assertThat(result).extracting(StackChannelEntity::getSortOrder).containsExactly(1, 2, 3);
        assertThat(result).extracting(StackChannelEntity::getLabel).containsExactly("Kotlin", "Java", "Angular");
        assertThat(result).extracting(StackChannelEntity::getLevel).containsExactly(40, 90, 60);
    }

    @Test
    @DisplayName("WHEN a stack goes to rows and back, THEN the same stack returns")
    void toEntities2() {
        Stack stack = new StackBuilder()
                .channels(List.of(buildChannel("Java", 100), buildChannel("Kubernetes", 60)))
                .build();

        Stack result = mapper.toStack(mapper.toEntities(stack));

        assertThat(result).isEqualTo(stack);
    }

    private StackChannelEntity buildRow(int sortOrder, String label, int level) {
        return StackChannelEntity.builder().sortOrder(sortOrder).label(label).level(level).build();
    }

    private StackChannel buildChannel(String label, int level) {
        return new StackChannelBuilder().label(label).level(level).build();
    }
}
