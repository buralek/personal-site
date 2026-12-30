package buralek.site.backend.integration.github.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * One branch from GitHub's GraphQL {@code refs}, with the commits on it, in
 * GitHub's own camelCase.
 *
 * <p>{@code target.history} is absent when the branch's tip is not a commit.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchRef(@Nullable Target target) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Target(@Nullable History history) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record History(@Nullable List<Commit> nodes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Commit(@Nullable String oid) {
    }
}
