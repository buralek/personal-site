package buralek.site.backend.controlpanels.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The body of {@code PUT /control-panels/stack}: every channel, in display
 * order. The list order is the order, so no channel carries one.
 *
 * <p>The compact constructor lets a missing {@code channels} through to
 * validation, which reports it.
 *
 * <p>The {@code @AssertTrue} method rejects two channels with one label. The
 * {@code stack_channels} table enforces the same rule, but a request that
 * broke it would reach the table and answer {@code 500}. Bean Validation
 * reports it as {@code labels_unique}.
 */
@Value.Builder
@Schema(description = "Every channel of the stack equalizer, in display order. A PUT replaces the whole stack.")
public record StackRequest(
        @Schema(description = "The bars, first to last. 1 to 12, each label once.")
        @NotNull @Size(min = 1, max = 12)
        List<@Valid @NotNull StackChannelRequest> channels) {

    public StackRequest {
        channels = channels == null ? null : List.copyOf(channels);
    }

    /** Two channels share no label. Missing labels are left to their own constraint. */
    @AssertTrue(message = "two channels have the same label")
    @Schema(hidden = true)
    public boolean isLabelsUnique() {
        if (channels == null) {
            return true;
        }
        Set<String> labels = new HashSet<>();
        return channels.stream()
                .filter(Objects::nonNull)
                .map(StackChannelRequest::label)
                .filter(Objects::nonNull)
                .allMatch(labels::add);
    }
}
