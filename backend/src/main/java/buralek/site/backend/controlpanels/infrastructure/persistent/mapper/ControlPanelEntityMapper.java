package buralek.site.backend.controlpanels.infrastructure.persistent.mapper;

import buralek.site.backend.controlpanels.domain.model.Availability;
import buralek.site.backend.controlpanels.domain.model.AvailabilityBuilder;
import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannel;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.ControlPanelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.StackChannelEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Maps between the control panel's rows and the domain models, in both
 * directions.
 *
 * <p>The domain nests, and a row cannot: {@code availability_level} becomes
 * {@code availability.level}. A stack channel has no sort order in the
 * domain; its position in the list is its order.
 */
@Component
public class ControlPanelEntityMapper {

    public Availability toAvailability(ControlPanelEntity entity) {
        return new AvailabilityBuilder()
                .level(entity.getAvailabilityLevel())
                .percent(entity.getAvailabilityPercent())
                .build();
    }

    /** The panel's one row, carrying the given availability. */
    public ControlPanelEntity toEntity(Availability availability) {
        return ControlPanelEntity.builder()
                .id(ControlPanelEntity.PANEL_ID)
                .availabilityLevel(availability.level())
                .availabilityPercent(availability.percent())
                .build();
    }

    /** The rows must arrive in display order: the list keeps it. */
    public Stack toStack(List<StackChannelEntity> entities) {
        return new StackBuilder()
                .channels(entities.stream().map(this::toChannel).toList())
                .build();
    }

    /** One row per channel, numbered 1, 2, 3 from the list position. */
    public List<StackChannelEntity> toEntities(Stack stack) {
        List<StackChannel> channels = stack.channels();
        return IntStream.range(0, channels.size())
                .mapToObj(index -> StackChannelEntity.builder()
                        .sortOrder(index + 1)
                        .label(channels.get(index).label())
                        .level(channels.get(index).level())
                        .build())
                .toList();
    }

    private StackChannel toChannel(StackChannelEntity entity) {
        return new StackChannelBuilder()
                .label(entity.getLabel())
                .level(entity.getLevel())
                .build();
    }
}
