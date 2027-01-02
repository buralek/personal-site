package buralek.site.backend.projects.application.dto;

import buralek.site.backend.projects.domain.model.ProjectState;
import io.swagger.v3.oas.annotations.media.Schema;
import org.immutables.value.Value;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * One project on the wire.
 *
 * <p>Component names are camelCase; the global snake_case strategy writes
 * {@code buildingId} as {@code building_id}. Renaming a component changes the
 * API.
 *
 * <p>Carries no display number. Each client numbers projects by their
 * position in the list.
 *
 * <p>{@code yearTo} is written as {@code "year_to": null} while the project
 * runs. {@code siteUrl} and {@code companyUrl} are written as {@code null} in
 * the same way when there is no address. None of these keys is ever omitted.
 */
@Value.Builder
@Schema(description = "One of the owner's projects, drawn as a facility on the station map.")
public record ProjectResponse(
        @Schema(description = "Stable key and path segment, the {project-id} of /projects/{project-id}.",
                example = "grocery-warehouse-automation")
        String url,

        @Schema(description = "Position in the list readers see. Two projects may share one; ties sort by url.",
                example = "4")
        int sortOrder,

        @Schema(description = "Which structure a client draws, by its catalog id. The backend does not know"
                + " the client's building catalog.", example = "warehouse")
        String buildingId,

        @Schema(description = "What kind of structure it is.", example = "ROBOTIC PICK HOUSE · TYPE-W")
        String facilityType,

        @Schema(description = "The map tag's short name.", example = "AUTOMATION WAREHOUSE")
        String shortLabel,

        @Schema(description = "The project's full name.", example = "Automated Grocery Warehouse")
        String name,

        @Schema(description = "How much of the project exists on this website.", example = "LIVE")
        ProjectState state,

        @Schema(description = "Where the project lives when it lives outside this website. Null opens the"
                + " project's own page on this website.", example = "https://github.com/buralek/personal-site",
                nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable String siteUrl,

        @Schema(description = "One or two sentences on what the project does.",
                example = "Robotics and conveyor control for an automated grocery warehouse.")
        String summary,

        @Schema(description = "First year of work.", example = "2021")
        int yearFrom,

        @Schema(description = "Last year of work, or null while the project still runs.", example = "2024",
                nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Integer yearTo,

        @Schema(description = "The company it was built at.", example = "Picnic")
        String company,

        @Schema(description = "The company's website, or null when it has none.",
                example = "https://jobs.picnic.app/en/about-picnic",
                nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable String companyUrl,

        @Schema(description = "The role held there.", example = "Senior Full-stack Engineer")
        String position,

        @Schema(description = "The technologies used, in display order.", example = "[\"Java\", \"Spring\"]")
        List<String> stack) {

    public ProjectResponse {
        stack = List.copyOf(stack);
    }
}
