package buralek.site.backend.integration.github.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.List;

/**
 * One week of GitHub's GraphQL contribution calendar, in GitHub's own
 * camelCase.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ContributionWeek(@Nullable List<Day> contributionDays) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Day(@Nullable LocalDate date, int contributionCount) {
    }
}
