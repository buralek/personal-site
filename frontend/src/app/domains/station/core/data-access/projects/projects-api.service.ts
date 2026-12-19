import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';
import { ProjectDto, ProjectsResponseDto } from './model/project.dto';
import {
  DrawableProjectDto,
  isDrawableProject,
  Project,
  ProjectsResponse,
} from './model/project.model';

/** Single place the path is spelled, so the mock responder can't drift from it. */
export const PROJECTS_PATH = '/projects';

/**
 * The station's facilities, fetched rather than hardcoded.
 *
 * This collection is the station's own, not any one project's: the index lists
 * every facility, so no single project's backend could serve it. Anything
 * deeper than `/projects/{project-id}` belongs to that project's own backend.
 *
 * What the page prints about the colony — how many facilities, how far back
 * they go — is derived from this list rather than typed into a template, so a
 * facility added here cannot leave a count behind contradicting it.
 *
 * This is also the one place the wire format is spoken: the response arrives as
 * {@link ProjectsResponseDto} and leaves as {@link Project}s, validated. The
 * app above this service never sees the DTO.
 */
@Service()
export class ProjectsApiService {
  private readonly url = injectApiUrl(PROJECTS_PATH);

  /**
   * `defaultValue` so consumers can iterate in every state — while loading and
   * after a failure the list is simply empty, and the map's chrome never has
   * to reserve space for an `undefined`.
   *
   * `parse` is the boundary where a response stops being a cast and starts
   * being checked: a facility naming a building the catalog cannot draw is
   * dropped here, so no consumer has to decide what to do about one. Dropping
   * rather than failing the whole resource is deliberate — one bad row costs
   * that one facility, where rejecting the payload would cost all seven and
   * leave a reader an empty surface over a page that still says `THARSIS`.
   *
   * Each dropped facility logs one `console.warn` naming its `url` and its
   * `building_id`. The backend accepts any building id, so the warning is how
   * the owner learns why a stored facility is missing from the map.
   *
   * `parse` then numbers the kept facilities by position, so the dossiers run
   * "01", "02", … without a gap where a facility was dropped. The backend
   * already sorts the list.
   *
   * Public because the error state belongs to the consumer: the page decides
   * what a failed fetch looks like, and reads `error()` here to know.
   */
  readonly resource = httpResource<ProjectsResponse>(() => this.url, {
    parse: (raw) => {
      const served = (raw as ProjectsResponseDto | null)?.projects ?? [];
      const projects = served
        .filter(keepDrawable)
        .map((project, index) => ({ ...project, number: facilityNumber(index) }));

      return { projects };
    },
    defaultValue: { projects: [] },
  });

  /**
   * The facilities themselves, with the envelope stripped. Unwrapped here
   * rather than in each consumer, so the wire's envelope never reaches a
   * template.
   */
  readonly projects = computed<Project[]>(() =>
    // `value()` throws once the resource has failed, so the guard keeps the
    // list empty instead.
    this.resource.hasValue() ? this.resource.value().projects : [],
  );
}

/** Keeps a facility the catalog can draw, and warns about one it cannot. */
function keepDrawable(dto: ProjectDto): dto is DrawableProjectDto {
  if (isDrawableProject(dto)) {
    return true;
  }
  console.warn(
    `Dropped project "${dto.url}": the building catalog has no building "${dto.building_id}".`,
  );

  return false;
}

/** The dossier number for a position: "01" for the first, "100" for the hundredth. */
function facilityNumber(index: number): string {
  return String(index + 1).padStart(2, '0');
}
