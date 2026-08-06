import { Component, computed, input } from '@angular/core';

import { BUILDINGS, BuildingId } from '../buildings-catalog';

/**
 * Attribute selector on `<g>` rather than an element selector: an element the
 * SVG spec doesn't recognise is skipped along with its whole subtree, so an
 * `<app-*>` host renders nothing inside an `<svg>`. Looks the building's
 * artwork up in the shared catalog and draws it as a referenced `<image>`, so
 * the artwork behind every building can change medium without touching this
 * component.
 *
 * Placement is supplied by the scene doing the drawing — the catalog knows
 * nothing about anyone's coordinate space — so the same component drops into a
 * page-wide horizon and into a small card without either side guessing the
 * other's numbers.
 */
@Component({
  selector: 'g[appBuilding]',
  templateUrl: './building.html',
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

  protected readonly art = computed(() => BUILDINGS[this.buildingId()]);
  protected readonly drawnWidth = computed(() => this.width() ?? this.art().width);
  protected readonly drawnHeight = computed(() => this.height() ?? this.art().height);
}
