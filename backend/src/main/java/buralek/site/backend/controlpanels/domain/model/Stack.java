package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

import java.util.List;

/**
 * The stack equalizer: every channel, in display order.
 *
 * <p>Build instances with {@code new StackBuilder()}.
 *
 * @param channels the bars, first to last
 */
@Value.Builder
public record Stack(List<StackChannel> channels) {

    public Stack {
        channels = List.copyOf(channels);
    }
}
