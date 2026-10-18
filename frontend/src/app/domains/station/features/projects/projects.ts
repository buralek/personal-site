import {
  afterNextRender,
  Component,
  computed,
  DestroyRef,
  ElementRef,
  inject,
  signal,
  viewChild,
  viewChildren,
} from '@angular/core';

import { HeadStat, PageHead } from '@station/core/components/page-head/page-head';
import { Project } from '@station/core/data-access/projects/model/project.model';
import { ProjectsApiService } from '@station/core/data-access/projects/projects-api.service';
import surfaceSprite from './assets/surface.svg';
import { Box } from './facility-inspector/card-placement';
import { FacilityInspector } from './facility-inspector/facility-inspector';
import { FacilityPad } from './facility-pad/facility-pad';
import { PROJECT_STRUCTURES, PROJECTS_SCENE, StructurePlacement } from './projects-buildings';

/** A facility paired with the plot it stands on. */
interface StakedFacility {
  project: Project;
  placement: StructurePlacement;
}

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
  imports: [FacilityInspector, FacilityPad, PageHead],
  templateUrl: './projects.html',
  styleUrl: './projects.css',
})
export class Projects {
  private readonly api = inject(ProjectsApiService);

  protected readonly surface = surfaceSprite;
  protected readonly projects = this.api.projects;
  protected readonly scene = PROJECTS_SCENE;

  /**
   * Which structure a reader has picked, by `url`, or `null` for none.
   *
   * Held here rather than in each pad: one selection exists on the map, so
   * picking a second structure releases the first without either pad knowing
   * the other is there.
   */
  protected readonly selected = signal<string | null>(null);

  /**
   * The facilities that have a plot on this map, each with it.
   *
   * A facility whose building has no placement is not drawn — the structure
   * would have nowhere to stand. That cannot happen from bad data, since the
   * service already dropped the rows whose building the catalog does not hold,
   * but it can happen from a placement list that has fallen behind the
   * catalog, and `.find` is what makes that a missing structure rather than a
   * thrown page: `noUncheckedIndexedAccess` is off, so indexing would hand
   * back an object the compiler believes in and `undefined` at runtime.
   */
  protected readonly staked = computed<StakedFacility[]>(() =>
    this.projects().flatMap((project) => {
      const placement = PROJECT_STRUCTURES.find(
        (structure) => structure.id === project.building_id,
      );

      return placement ? [{ project, placement }] : [];
    }),
  );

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

  /**
   * The facility whose dossier is open, if one is.
   *
   * Derived from the selection rather than stored beside it: two signals
   * holding "which url" and "which project" would be one chance to disagree,
   * and the card is rendered from this one.
   */
  protected readonly selectedProject = computed(
    () => this.staked().find((facility) => facility.project.url === this.selected())?.project,
  );

  private readonly pads = viewChildren(FacilityPad);
  private readonly band = viewChild.required<ElementRef<HTMLElement>>('band');

  /**
   * The map band's size in pixels, which is the box the card has to stay
   * inside.
   *
   * Observed rather than read once: the band is `aspect-ratio`-sized, so it
   * changes with the window, and an open card has to follow its structure when
   * it does.
   */
  protected readonly bandSize = signal({ width: 0, height: 0 });

  /**
   * The selected structure's box in the band's pixels, or `null` when nothing
   * is selected.
   *
   * Measured from the pad itself. It depends on `bandSize` so that a resize
   * re-reads it — the structures move with the band, and the card follows.
   */
  protected readonly structureBox = computed<Box | null>(() => {
    const url = this.selected();
    this.bandSize();

    if (url === null) {
      return null;
    }

    const pad = this.pads().find((candidate) => candidate.project().url === url);

    return pad?.boxWithin(this.band().nativeElement) ?? null;
  });

  constructor() {
    const observer = new ResizeObserver(([entry]) =>
      this.bandSize.set({
        width: entry.contentRect.width,
        height: entry.contentRect.height,
      }),
    );

    // After the first render, because a view child does not exist before it.
    afterNextRender(() => observer.observe(this.band().nativeElement));
    inject(DestroyRef).onDestroy(() => observer.disconnect());
  }

  protected pick(url: string): void {
    this.selected.set(url);
  }

  /**
   * Closes the dossier and puts focus back on the structure that opened it.
   *
   * The card is removed from the DOM when the selection clears, so focus would
   * otherwise fall to the document body — a reader navigating by keyboard
   * would lose their place on the map entirely.
   */
  protected close(): void {
    const closing = this.selected();
    this.selected.set(null);

    if (closing !== null) {
      this.pads()
        .find((pad) => pad.project().url === closing)
        ?.focus();
    }
  }
}
