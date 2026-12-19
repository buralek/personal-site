package buralek.site.backend.integration.github.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

/**
 * GitHub's answer to listing a workflow's runs, in GitHub's own snake_case.
 * Only the fields the client reads are declared.
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record WorkflowRunsResponse(@Nullable List<Run> workflowRuns) {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Run(@Nullable String status, @Nullable String conclusion, @Nullable String headSha) {
    }
}
