import { Component, computed, ElementRef, input, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';

import { BACKDROPS } from '@station/core/components/building/backdrops-catalog';
import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
import { Project, ProjectState } from '@station/core/data-access/projects/model/project.model';

/** The legend's own key names, so one facility reads alike in three places. */
const STATE_CLASS: Record<ProjectState, string> = {
  LIVE: 'live',
  SHIPPING: 'ship',
  EXPERIMENT: 'exp',
  ARCHIVED: 'arc',
};

/**
 * Clearance kept inside the plate, in the backdrop's own units: above a
 * building's crown, and at each side. Without them a tall building touches the
 * top edge and a wide one runs off the sides, and the plate stops reading as a
 * scene the building stands in.
 */
const CROWN_HEADROOM = 12;
const SIDE_INSET = 10;

/**
 * The id of a dossier's name element, which labels the card.
 *
 * Built from the project's `url`, which is unique per facility: a phone lists
 * every dossier on one page, so a fixed id would repeat once per card.
 * Exported so a host that labels itself by the name reads the same id.
 */
export function dossierNameId(project: Project): string {
  return `facility-${project.url}-name`;
}

/**
 * One facility's dossier card: its head, its drawing, what state it is in, and
 * the way into it.
 *
 * Content only. It knows nothing about where it sits or whether it can close.
 * The map floats one beside a structure through `FacilityInspector`, which
 * projects its × into the head. A phone lists one per facility, with nothing
 * projected.
 */
@Component({
  selector: 'app-facility-dossier',
  imports: [RouterLink],
  templateUrl: './facility-dossier.html',
  styleUrl: './facility-dossier.css',
})
export class FacilityDossier {
  readonly project = input.required<Project>();

  /**
   * The navy head band. Public because the inspector measures its height to
   * decide which colour its nub takes.
   */
  readonly head = viewChild.required<ElementRef<HTMLElement>>('head');

  protected readonly nameId = computed(() => dossierNameId(this.project()));

  /**
   * The flat side-on drawing, not the angled one: the map shows the structure
   * from orbit, and a card describing it shows its elevation.
   *
   * The box is sized from the artwork's own numbers, which is the whole of
   * what the design's measuring loop was for — its art was a scene with a
   * building somewhere inside it, and ours is already cropped to the building.
   */
  protected readonly art = computed(() => BUILDINGS[this.project().building_id].sideView);

  /** The scene this building stands on — the ground, or the sea. */
  protected readonly backdrop = computed(
    () => BACKDROPS[BUILDINGS[this.project().building_id].backdrop],
  );

  /**
   * Where the building stands on the backdrop, as percentages of the plate.
   *
   * Worked in the backdrop's own units and converted at the end, which is the
   * same contract the map's structures follow: the numbers stay checkable
   * against the artwork instead of being pre-divided into fractions.
   *
   * The building is drawn as large as three limits allow — its crown has to
   * clear the top of the plate, whatever it carries below its contact line has
   * to fit in the band under that line, and the whole of it has to fit between
   * the sides. Its own baseline then lands exactly on the backdrop's contact
   * line, which is what makes a vessel sit in the water rather than on it.
   */
  protected readonly plant = computed(() => {
    const art = this.art();
    const backdrop = this.backdrop();
    const band = backdrop.height - backdrop.contactY;

    const height = Math.min(
      (backdrop.contactY - CROWN_HEADROOM) / art.baseline,
      art.baseline < 1 ? band / (1 - art.baseline) : Infinity,
      ((backdrop.width - SIDE_INSET * 2) * art.height) / art.width,
    );

    return {
      widthPercent: ((height * art.width) / art.height / backdrop.width) * 100,
      heightPercent: (height / backdrop.height) * 100,
      bottomPercent: ((band - (1 - art.baseline) * height) / backdrop.height) * 100,
    };
  });

  protected readonly stateClass = computed(() => STATE_CLASS[this.project().state]);

  /**
   * `2017 → 2022` while the facility ran, `2019 → NOW` while it still does.
   *
   * `NOW` is a rendering of a null `year_to`, never a stored string — which is
   * what stops an archived facility from claiming it is still running.
   */
  protected readonly years = computed(() => {
    const project = this.project();

    return `${project.year_from} → ${project.year_to ?? 'NOW'}`;
  });
}
