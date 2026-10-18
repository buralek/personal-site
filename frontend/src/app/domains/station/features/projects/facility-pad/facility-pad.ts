import { Component, computed, ElementRef, inject, input, output, viewChild } from '@angular/core';

import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
import { Project, ProjectState } from '@station/core/data-access/projects/model/project.model';
import { Box } from '../facility-inspector/card-placement';
import { StructurePlacement } from '../projects-buildings';

/** The legend's own key names, so a dot and its legend entry cannot diverge. */
const STATE_CLASS: Record<ProjectState, string> = {
  LIVE: 'live',
  SHIPPING: 'ship',
  EXPERIMENT: 'exp',
  ARCHIVED: 'arc',
};

/**
 * One facility standing on the surface map: its isometric sprite, the tag
 * naming it, the hint under it and the reticle around it — all inside a single
 * `<button>`.
 *
 * The sprite *is* the click target. The design laid transparent pads over
 * artwork baked into the backdrop; now each structure is its own asset placed
 * at its own bounding box, so the thing a reader aims at and the thing they see
 * are one element. There is nothing to keep in step.
 *
 * Placement arrives in the scene's design units alongside the box they are
 * measured in, and is converted to percentages here. Percentages are what keep
 * a structure on its terrain mark: both scale with the same container, so the
 * ground drawn under a facility stays under it at every width.
 */
@Component({
  selector: 'app-facility-pad',
  templateUrl: './facility-pad.html',
  styleUrl: './facility-pad.css',
  host: {
    '[class.tag-inside]': 'placement().tagInside',
    '[style.left.%]': 'leftPercent()',
    '[style.top.%]': 'topPercent()',
    '[style.width.%]': 'widthPercent()',
    '[style.height.%]': 'heightPercent()',
  },
})
export class FacilityPad {
  readonly project = input.required<Project>();
  readonly placement = input.required<StructurePlacement>();
  /** The design-unit box the placement is measured in. */
  readonly sceneWidth = input.required<number>();
  readonly sceneHeight = input.required<number>();
  readonly selected = input(false);

  /**
   * Which facility was picked, by `url`.
   *
   * The pad reports and does not decide: the page holds which structure is
   * selected, so selecting a second one deselects the first without either pad
   * knowing the other exists.
   *
   * Named `picked` rather than `select`, which is a native DOM event: an
   * output sharing a native event's name also catches that event bubbling up
   * from anything inside the button, and would hand the page a DOM `Event`
   * where it expected a `url`.
   */
  readonly picked = output<string>();

  /**
   * The angled drawing, not the side-on one: this is a structure seen from
   * orbit. The home page's horizon consumes the catalog's `sideView`.
   */
  protected readonly art = computed(() => BUILDINGS[this.project().building_id].isometric);

  protected readonly stateClass = computed(() => STATE_CLASS[this.project().state]);

  /** `01 · SS7 RELAY TOWER` — the map's own short copy, not the facility name. */
  protected readonly tagLabel = computed(
    () => `${this.project().number} · ${this.project().short_label}`,
  );

  /**
   * Everything the tag says, plus the state the LED says in colour alone — a
   * reader who cannot see the dot is still told whether the facility is live.
   */
  protected readonly accessibleName = computed(() => {
    const project = this.project();

    return `${this.tagLabel()}, ${project.name}, ${project.state}`;
  });

  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly button = viewChild.required<ElementRef<HTMLButtonElement>>('button');

  /**
   * Where this structure sits inside `container`, in pixels.
   *
   * Measured rather than converted from its placement: the structure's box on
   * screen depends on the canvas's `max(100%, 1440px)` crop, and a second copy
   * of that rule in TypeScript is the kind of thing that survives a change to
   * the first one.
   */
  boxWithin(container: HTMLElement): Box {
    const pad = this.host.nativeElement.getBoundingClientRect();
    const within = container.getBoundingClientRect();

    return {
      x: pad.left - within.left,
      y: pad.top - within.top,
      width: pad.width,
      height: pad.height,
    };
  }

  /**
   * Put focus back on this structure.
   *
   * Called by the page when the dossier card closes: the reader's focus was
   * inside a card that no longer exists, and the structure they opened it from
   * is where they left off.
   */
  focus(): void {
    this.button().nativeElement.focus();
  }

  protected readonly leftPercent = computed(() => (this.placement().x / this.sceneWidth()) * 100);
  protected readonly topPercent = computed(() => (this.placement().y / this.sceneHeight()) * 100);
  protected readonly widthPercent = computed(
    () => (this.placement().width / this.sceneWidth()) * 100,
  );
  protected readonly heightPercent = computed(
    () => (this.placement().height / this.sceneHeight()) * 100,
  );
}
