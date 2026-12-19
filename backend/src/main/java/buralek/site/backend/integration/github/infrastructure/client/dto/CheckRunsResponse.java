package buralek.site.backend.integration.github.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

/**
 * GitHub's answer to listing a commit's check runs, in GitHub's own
 * snake_case. Only the fields the client reads are declared.
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record CheckRunsResponse(@Nullable List<CheckRun> checkRuns) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CheckRun(@Nullable Output output) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Output(@Nullable String summary) {
    }
}
