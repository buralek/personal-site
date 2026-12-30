package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;

import java.util.List;

/**
 * The stack equalizer on the wire. {@code GET /control-panels} nests it, and
 * {@code /control-panels/stack} serves it alone.
 */
@Value.Builder
@Schema(description = "The stack equalizer: every channel, in display order.")
public record StackResponse(
        @Schema(description = "The bars, first to last. Clients draw them in this order.")
        List<StackChannelResponse> channels) {

    public StackResponse {
        channels = List.copyOf(channels);
    }
}
