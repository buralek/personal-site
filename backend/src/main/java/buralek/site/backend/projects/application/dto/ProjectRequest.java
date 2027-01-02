package buralek.site.backend.projects.application.dto;

import buralek.site.backend.projects.domain.model.ProjectState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The body of {@code PUT /projects/{project-id}}: every field of one project.
 *
 * <p>No {@code url} field: the url comes from the path only, so the two can
 * never disagree.
 *
 * <p>Jackson calls the record constructor directly, so {@code @NotNull} is
 * the only guard against a missing property. That is why the numbers are
 * boxed types, and why the compact constructor lets a missing {@code stack}
 * through to validation.
 *
 * <p>The {@code @AssertTrue} method checks a rule across fields. The
 * {@code projects} table enforces the same rule, but a request that broke it
 * would reach the table and answer {@code 500}. Bean Validation reports the
 * method under its property name, {@code year_to_not_before_year_from}.
 */
@Value.Builder
@Schema(description = "Every field of one project. A PUT replaces the whole project.")
public record ProjectRequest(
        @Schema(description = "Which structure a client draws, by its catalog id. Any valid id is accepted;"
                + " the backend does not know the client's building catalog.", example = "warehouse")
        @NotNull @Pattern(regexp = "^[a-z][a-z0-9-]*$") @Size(max = 64)
        String buildingId,

        @Schema(description = "What kind of structure it is.", example = "ROBOTIC PICK HOUSE · TYPE-W")
        @NotBlank @Size(max = 64)
        String facilityType,

        @Schema(description = "The map tag's short name.", example = "AUTOMATION WAREHOUSE")
        @NotBlank @Size(max = 64)
        String shortLabel,

        @Schema(description = "The project's full name.", example = "Automated Grocery Warehouse")
        @NotBlank @Size(max = 64)
        String name,

        @Schema(description = "How much of the project exists on this website.", example = "LIVE")
        @NotNull
        ProjectState state,

        @Schema(description = "Where the project lives when it lives outside this website, starting with https://"
                + " or http://. Null opens the project's own page on this website.",
                example = "https://github.com/buralek/personal-site", nullable = true)
        @Size(max = 500) @Pattern(regexp = "^https?://\\S+$")
        @Nullable String siteUrl,

        @Schema(description = "One or two sentences on what the project does.",
                example = "Robotics and conveyor control for an automated grocery warehouse.")
        @NotBlank @Size(max = 500)
        String summary,

        @Schema(description = "First year of work.", example = "2021")
        @NotNull @Min(1990) @Max(2100)
        Integer yearFrom,

        @Schema(description = "Last year of work, or null while the project still runs.",
                example = "2024", nullable = true)
        @Min(1990) @Max(2100)
        @Nullable Integer yearTo,

        @Schema(description = "The company it was built at.", example = "Picnic")
        @NotBlank @Size(max = 64)
        String company,

        @Schema(description = "The company's website, starting with https:// or http://, or null when it has none.",
                example = "https://jobs.picnic.app/en/about-picnic", nullable = true)
        @Size(max = 500) @Pattern(regexp = "^https?://\\S+$")
        @Nullable String companyUrl,

        @Schema(description = "The role held there.", example = "Senior Full-stack Engineer")
        @NotBlank @Size(max = 64)
        String position,

        @Schema(description = "The technologies used, in display order. May be empty.",
                example = "[\"Java\", \"Spring\"]")
        @NotNull @Size(max = 20)
        List<@NotBlank @Size(max = 32) String> stack,

        @Schema(description = "Position in the list readers see. Two projects may share one; ties sort by url.",
                example = "1")
        @NotNull @PositiveOrZero
        Integer sortOrder) {

    public ProjectRequest {
        stack = stack == null ? null : List.copyOf(stack);
    }

    /** A project cannot end before it starts. */
    @Schema(hidden = true)
    @AssertTrue(message = "must not be before year_from")
    public boolean isYearToNotBeforeYearFrom() {
        return yearTo == null || yearFrom == null || yearTo >= yearFrom;
    }
}
