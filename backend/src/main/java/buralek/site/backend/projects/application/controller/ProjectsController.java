package buralek.site.backend.projects.application.controller;

import buralek.site.backend.common.security.application.config.SecurityConfig;
import buralek.site.backend.projects.application.dto.ProjectRequest;
import buralek.site.backend.projects.application.dto.ProjectResponse;
import buralek.site.backend.projects.application.dto.ProjectsResponse;
import buralek.site.backend.projects.application.dto.SavedProjectResult;
import buralek.site.backend.projects.application.service.ProjectApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Serves {@code /projects}, at the root of the API host: no {@code /api}
 * prefix and no version segment.
 *
 * <p>The station serves the list and each single project. Routes below
 * {@code /projects/{project-id}} belong to that project's own backend.
 *
 * <p>Reads are public. {@code PUT} and {@code DELETE} need the owner's bearer
 * token, which {@link SecurityConfig} enforces before a request gets here.
 *
 * <p>No class-level {@code @Validated}: it would switch off Spring MVC's own
 * parameter validation, and an invalid path id would then end as a
 * {@code 500} instead of a {@code 400}.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Projects", description = "The owner's projects, drawn as facilities on the station map.")
public class ProjectsController {

    private static final String PROJECT_ID_PATTERN = "^[a-z][a-z0-9-]*$";
    private static final int PROJECT_ID_MAX_LENGTH = 64;
    private static final String PROJECT_ID_DESCRIPTION =
            "The project's url, its stable key, such as order-entry.";

    private final ProjectApplicationService projectApplicationService;

    @GetMapping(path = "/projects", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List every project", description = "Serves every project, sorted by sort_order, then url.")
    public ProjectsResponse getProjects() {
        return projectApplicationService.getProjects();
    }

    @GetMapping(path = "/projects/{project-id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Read one project", description = "Answers 404 when no project has the url.")
    public ProjectResponse getProject(
            @Parameter(description = PROJECT_ID_DESCRIPTION)
            @PathVariable("project-id")
            @Pattern(regexp = PROJECT_ID_PATTERN) @Size(max = PROJECT_ID_MAX_LENGTH)
            String projectId) {
        return projectApplicationService.getProject(projectId);
    }

    @PutMapping(path = "/projects/{project-id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Create or replace one project",
            description = "Answers 201 with a Location header when the url was new, 200 when it replaced a project.")
    public ResponseEntity<ProjectResponse> putProject(
            @Parameter(description = PROJECT_ID_DESCRIPTION)
            @PathVariable("project-id")
            @Pattern(regexp = PROJECT_ID_PATTERN) @Size(max = PROJECT_ID_MAX_LENGTH)
            String projectId,
            @Valid @RequestBody ProjectRequest request) {
        SavedProjectResult result = projectApplicationService.putProject(projectId, request);
        if (result.created()) {
            return ResponseEntity
                    .created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                    .body(result.project());
        }
        return ResponseEntity.ok(result.project());
    }

    @DeleteMapping("/projects/{project-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = SecurityConfig.BEARER_SCHEME)
    @Operation(summary = "Delete one project", description = "Always answers 204, also when no project had the url.")
    public void deleteProject(
            @Parameter(description = PROJECT_ID_DESCRIPTION)
            @PathVariable("project-id")
            @Pattern(regexp = PROJECT_ID_PATTERN) @Size(max = PROJECT_ID_MAX_LENGTH)
            String projectId) {
        projectApplicationService.deleteProject(projectId);
    }
}
