package buralek.site.backend.controlpanels.domain.model;

import org.immutables.value.Value;

import java.util.List;

/**
 * The contribution heat grid and the total printed above it.
 *
 * <p>Build instances with {@code new CommitActivityBuilder()}.
 *
 * @param total   contributions across the window the grid covers
 * @param heatmap one intensity per day, oldest first, in whole weeks from
 *                Sunday to Saturday: 0.1 for a day without contributions or
 *                still to come, from 0.4 to 1 for any other
 */
@Value.Builder
public record CommitActivity(int total, List<Double> heatmap) {

    public CommitActivity {
        heatmap = List.copyOf(heatmap);
    }
}
