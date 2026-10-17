import { Component, computed, inject } from '@angular/core';

import { HeadStat, PageHead } from '@station/core/components/page-head/page-head';
import { ProjectsApiService } from '@station/core/data-access/projects/projects-api.service';
import surfaceSprite from './assets/surface.svg';

/**
 * The surface map: the page behind nav item 02, where the station's facilities
 * are staked out across the Tharsis terrain and a reader walks into one.
 *
 * The map is a band of fixed proportions holding a canvas, and the canvas is
 * the scene's coordinate space — the terrain fills it exactly, so a structure
 * placed as a percentage of that canvas lands on the ground drawn for it.
 * Everything in the four corners is chrome around that one surface.
 *
 * What the page says about the colony is counted from what it was served, so
 * no figure on it can outlive the facilities behind it. Each reads empty-safe:
 * with nothing served the head shows `00`, the sector `0 STRUCTURES STAKED`
 * and the span a dash — which is what a reader sees when the endpoint is down,
 * and is the page's job rather than an edge case for later.
 */
@Component({
  selector: 'app-projects',
  imports: [PageHead],
  templateUrl: './projects.html',
  styleUrl: './projects.css',
})
export class Projects {
  private readonly api = inject(ProjectsApiService);

  protected readonly surface = surfaceSprite;
  protected readonly projects = this.api.projects;

  /** Zero-padded to two digits, so it reads `07` beside the design's `01`. */
  private readonly facilityCount = computed(() => String(this.projects().length).padStart(2, '0'));

  /**
   * The year the colony's first facility was staked, as an open range.
   *
   * A dash when nothing was served: `Math.min` of no arguments is `Infinity`,
   * and a head reading `Infinity →` is worse than one admitting it knows
   * nothing yet.
   */
  private readonly span = computed(() => {
    const years = this.projects().map((project) => project.year_from);

    return years.length > 0 ? `${Math.min(...years)} →` : '—';
  });

  /**
   * The figures beside the heading.
   *
   * `FACILITIES` and `SPAN` describe the facilities themselves, so they are
   * counted from what was served. `REGION` and `SURVEYED` are the map's own
   * copy — facts about the plate being surveyed, not about any project — and
   * stay written here.
   */
  protected readonly stats = computed<readonly HeadStat[]>(() => [
    { label: 'FACILITIES', value: this.facilityCount() },
    { label: 'REGION', value: 'MONS' },
    { label: 'SURVEYED', value: '100%' },
    { label: 'SPAN', value: this.span() },
  ]);
}
