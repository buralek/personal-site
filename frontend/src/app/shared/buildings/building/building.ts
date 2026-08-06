import { Component, computed, input } from '@angular/core';

import { BUILDINGS, BuildingId } from '../buildings-manifest';

/**
 * Attribute selector on `<g>` rather than an element selector: an element the
 * SVG spec doesn't recognise is skipped along with its whole subtree, so an
 * `<app-*>` host renders nothing inside an `<svg>`. Looks the building up in
 * the shared manifest and draws it as a referenced `<image>`, so the artwork
 * behind every building can change medium without touching this component.
 */
@Component({
  selector: 'g[appBuilding]',
  templateUrl: './building.html',
})
export class Building {
  readonly buildingId = input.required<BuildingId>();

  protected readonly sprite = computed(
    () => BUILDINGS.find((building) => building.id === this.buildingId())!,
  );
}
