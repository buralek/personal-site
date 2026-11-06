import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';
import { ProjectsResponseDto } from './model/project.dto';
import { isDrawableProject, Project, ProjectsResponse } from './model/project.model';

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
   * Public because the error state belongs to the consumer: the page decides
   * what a failed fetch looks like, and reads `error()` here to know.
   */
  readonly resource = httpResource<ProjectsResponse>(() => this.url, {
    parse: (raw) => {
      const served = (raw as ProjectsResponseDto | null)?.projects ?? [];

      return { projects: served.filter(isDrawableProject) };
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
