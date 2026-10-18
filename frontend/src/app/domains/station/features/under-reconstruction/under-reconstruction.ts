import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { PageHead } from '@station/core/components/page-head/page-head';
import { ProjectsApiService } from '@station/core/data-access/projects/projects-api.service';

/** What the page says about the work, with or without a facility to name. */
const REBUILDING =
  'is being rebuilt. The plot is staked and the site plan is drawn; the structure is not.';

/**
 * Where `CHECK THE BUILDING` lands for a facility that has no page of its own
 * yet: the facility is being rebuilt, and here is the way back to the map.
 *
 * It is the fallback under `projects/:slug`, and it is a fallback by route
 * order alone — a project that ships its own domain is mounted above this one
 * and overtakes it. Nothing here, and nothing in the payload, records which
 * facilities have pages; there is no flag to keep in step.
 *
 * Not an error page. A `slug` that matches nothing is far more likely to be a
 * facility that was renamed than a reader inventing URLs, so the unmatched
 * rendering says the same thing in general terms rather than "not found" —
 * and either way the useful thing on the page is the link home.
 */
@Component({
  selector: 'app-under-reconstruction',
  imports: [PageHead, RouterLink],
  templateUrl: './under-reconstruction.html',
  styleUrls: ['../../core/styles/panel.css', './under-reconstruction.css'],
})
export class UnderReconstruction {
  private readonly api = inject(ProjectsApiService);

  /**
   * The facility's path segment, bound from the route by the router.
   *
   * Optional because the type cannot promise what the route table does: this
   * component is only ever mounted at a path carrying `:slug`.
   */
  readonly slug = input<string>();

  /**
   * The facility the reader was trying to reach, if the station serves one
   * under this slug.
   *
   * `undefined` while the request is in flight, because the resource's default
   * is an empty list — which is exactly the rendering wanted during loading.
   * The generic version says less, never something that has to be taken back,
   * and the page fills in the facility's name once it knows it.
   */
  private readonly facility = computed(() => {
    const slug = this.slug();

    return slug ? this.api.projects().find((project) => project.url === slug) : undefined;
  });

  protected readonly kicker = computed(() => {
    const facility = this.facility();

    return facility
      ? `FACILITY ${facility.number} · ${facility.facility_type}`
      : 'THE FACILITIES · MARS SURFACE';
  });

  /** Named or not, the facility gets the same sentence said about it. */
  protected readonly lede = computed(
    () => `${this.facility()?.name ?? 'This facility'} ${REBUILDING}`,
  );

  /** Named so the notice can address the facility, or the colony in general. */
  protected readonly subject = computed(() => this.facility()?.short_label ?? 'THIS FACILITY');
}
