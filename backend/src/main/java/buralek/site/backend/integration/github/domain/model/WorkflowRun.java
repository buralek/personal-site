package buralek.site.backend.integration.github.domain.model;

import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

/**
 * One run of a GitHub Actions workflow.
 *
 * <p>Build instances with {@code new WorkflowRunBuilder()}.
 *
 * @param status     GitHub's status, such as {@code queued},
 *                   {@code in_progress} or {@code completed}
 * @param conclusion GitHub's conclusion, such as {@code success} or
 *                   {@code failure}; {@code null} until the run completes
 * @param headSha    the commit the run built
 */
@Value.Builder
public record WorkflowRun(String status, @Nullable String conclusion, String headSha) {
}
