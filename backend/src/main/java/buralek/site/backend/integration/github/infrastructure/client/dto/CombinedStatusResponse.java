package buralek.site.backend.integration.github.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

/**
 * GitHub's combined status of a commit: the latest status per context, in
 * GitHub's own snake_case. Only the fields the client reads are declared.
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record CombinedStatusResponse(@Nullable List<CommitStatus> statuses) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommitStatus(@Nullable String context, @Nullable String description) {
    }
}
