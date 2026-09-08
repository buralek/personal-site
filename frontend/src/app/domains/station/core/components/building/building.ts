import { Component, computed, input } from '@angular/core';

import { BUILDINGS, BuildingId } from './buildings-catalog';

/**
 * Looks a building's artwork up in the shared catalog and draws its side view
 * as a referenced image, so the artwork behind every building can change medium
 * without touching this component.
 *
 * Placement is supplied by the scene doing the drawing — the catalog knows
 * nothing about anyone's coordinate space — so the same component drops into a
 * page-wide horizon and into a small card without either side guessing the
 * other's numbers.
 *
 * Placement arrives in the scene's design units alongside the size of the box
 * they describe, and is converted to percentages of that box. Percentages are
 * what keep a building locked to its backdrop: both scale with the same
 * container, so a horizon drawn in the artwork stays under the buildings
 * standing on it at every width.
 */
@Component({
  selector: 'app-building',
  templateUrl: './building.html',
  styleUrl: './building.css',
  host: {
    '[style.left.%]': 'leftPercent()',
    '[style.top.%]': 'topPercent()',
    '[style.width.%]': 'widthPercent()',
    '[style.height.%]': 'heightPercent()',
  },
})
export class Building {
  readonly buildingId = input.required<BuildingId>();
  readonly x = input(0);
  readonly y = input(0);
  /**
   * Both fall back to the artwork's natural size, so a consumer that only
   * cares *which* building it draws can omit them and still get correct
   * proportions.
   */
  readonly width = input<number>();
  readonly height = input<number>();
  /** The design-unit box `x`/`y`/`width`/`height` are measured in. */
  readonly sceneWidth = input.required<number>();
  readonly sceneHeight = input.required<number>();

  /**
   * The side-on drawing, not the angled one: this component draws buildings
   * standing on a horizon. The surface map consumes the catalog's `isometric`
   * view directly, so there is no view to choose between here.
   */
  protected readonly art = computed(() => BUILDINGS[this.buildingId()].sideView);
  protected readonly name = computed(() => BUILDINGS[this.buildingId()].name);

  private readonly drawnWidth = computed(() => this.width() ?? this.art().width);
  private readonly drawnHeight = computed(() => this.height() ?? this.art().height);

  protected readonly leftPercent = computed(() => (this.x() / this.sceneWidth()) * 100);
  protected readonly topPercent = computed(() => (this.y() / this.sceneHeight()) * 100);
  protected readonly widthPercent = computed(() => (this.drawnWidth() / this.sceneWidth()) * 100);
  protected readonly heightPercent = computed(
    () => (this.drawnHeight() / this.sceneHeight()) * 100,
  );
}
