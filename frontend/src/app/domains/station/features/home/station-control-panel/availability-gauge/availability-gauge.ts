import { Component, computed, inject } from '@angular/core';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';
import dialSprite from './assets/gauge-dial.svg';
import needleSprite from './assets/gauge-needle.svg';

/**
 * The dial is a half circle — its face, its coloured zones and its tick marks
 * all run from due left to due right — so the needle's whole travel is 180°,
 * and 0 is straight up at the midpoint of the sweep.
 */
const GAUGE_SWEEP_DEGREES = 180;

/**
 * Availability as a swept-needle gauge: OPEN on the left, BUSY on the right.
 *
 * Two referenced sprites, one over the other, rather than one inline `<svg>`:
 * the dial is drawn artwork and belongs in a file like every other piece of
 * artwork here, and the one thing that is computed — where the needle points —
 * is a rotation of the whole needle sprite, which CSS can apply to an `<img>`
 * without reaching inside it. Both sprites carry the same `200 × 140` box, so
 * overlaying them registers the needle to the pivot at every width.
 *
 * The zone names are HTML rather than `<text>` in the dial: a referenced sprite
 * renders in its own document and never sees the page's webfonts, so `Space
 * Mono` inside the file would silently fall back to whatever monospace the
 * machine has.
 *
 * It reads its own slice off the panel's service rather than taking it as an
 * input, so the plate's template names the instrument and nothing else. That
 * is not a second fetch: the service is a root singleton holding one
 * `httpResource`, so all four instruments read the response the panel already
 * asked for.
 */
@Component({
  selector: 'app-availability-gauge',
  templateUrl: './availability-gauge.html',
  styleUrl: './availability-gauge.css',
})
export class AvailabilityGauge {
  private readonly controlPanelsService = inject(ControlPanelsApiService);

  protected readonly dial = dialSprite;
  protected readonly needle = needleSprite;

  /**
   * `undefined` until the panel's request lands. What an unread instrument
   * looks like is this component's decision — a dial, a readout and a heat
   * grid each sit empty differently, and nothing above them has an answer that
   * is right for all three.
   */
  protected readonly availability = computed(
    () => this.controlPanelsService.panel()?.availability,
  );

  /**
   * The needle sprite's CSS rotation, or `null` while there is nothing to point
   * at.
   *
   * Degrees run clockwise from straight up, which is how the sprite is drawn:
   * -90° at 0%, 0° at 50%, +90° at 100%. Clamped, because a needle is a
   * physical claim — past the end of its dial it would point at nothing, and a
   * reading outside 0–100 is the endpoint's bug rather than something to draw.
   */
  protected readonly needleRotation = computed(() => {
    const reading = this.availability();

    if (reading === undefined) {
      return null;
    }

    const percent = Math.min(Math.max(reading.percent, 0), 100);
    // Multiply before dividing: `(55 / 100) * 180` lands on 9.000000000000014
    // in binary floating point, and that whole string reaches the DOM.
    const angle = (percent * GAUGE_SWEEP_DEGREES) / 100 - GAUGE_SWEEP_DEGREES / 2;

    return `rotate(${angle}deg)`;
  });
}
