import { Component, computed, input } from '@angular/core';

import { skyFor } from './hobbies-sky-catalog';

/**
 * Looks a hobby's sky up in the shared catalog and draws it as a referenced
 * image, mirroring `Building`. An id the catalog does not know draws the empty
 * sky, so a hobby added before its artwork still shows.
 *
 * Unlike a building, a sky is never placed in a scene, so there is no position
 * or scene box to take: it fills the width it is given, and its height follows
 * from the artwork's own proportions. Nor does it take a number — whatever is
 * printed over a sky is drawn by the chart that uses it, so this stays a plain
 * drawing of one asset.
 */
@Component({
  selector: 'app-hobbies-sky',
  templateUrl: './hobbies-sky.html',
  styleUrl: './hobbies-sky.css',
  host: {
    '[style.aspect-ratio]': 'aspectRatio()',
  },
})
export class HobbiesSky {
  /** Any hobby id: a plain string, because the backend does not know the catalog. */
  readonly skyId = input.required<string>();

  protected readonly art = computed(() => skyFor(this.skyId()));

  /** From the catalog, so the sky's shape has exactly one source. */
  protected readonly aspectRatio = computed(() => `${this.art().width} / ${this.art().height}`);
}
