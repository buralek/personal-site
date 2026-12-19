package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

/**
 * One bar of the stack equalizer.
 *
 * <p>Build instances with {@code new StackChannelBuilder()}.
 *
 * @param label the technology, such as {@code Java}
 * @param level self-rated proficiency, 0 to 100
 */
@Value.Builder
public record StackChannel(String label, int level) {
}
