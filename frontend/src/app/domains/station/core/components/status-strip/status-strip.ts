import { Component, input } from '@angular/core';

/**
 * One reading in the strip's right-hand group.
 *
 * Three parts because the two pages that use it need three: Home reads
 * `LOCAL 14:22 UTC+1`, the contacts console reads `UTC 14:22`, and one of
 * Home's readings is a bare coordinate with nothing emphasised at all.
 */
export interface StripReading {
  /** Text before the emphasised value — `LOCAL`, `UTC`, or the whole reading. */
  label: string;
  /** The emphasised half, set brighter. Omitted, the label stands alone. */
  value?: string;
  /** Text after the value, such as a timezone offset. */
  suffix?: string;
}

/**
 * Where the station is and what time it is there — the readings a page passes
 * when its strip reports the station's own time and place.
 *
 * One definition rather than a copy per page: these are facts about the
 * station, not about a page, so two pages disagreeing about the station's
 * own coordinates would be a bug no reviewer would catch by reading either
 * file alone. A page with something else to report passes its own array.
 *
 * Static text. Making the clock live is a separate concern, and one page
 * ticking while another does not would read as a bug rather than a feature.
 */
export const STATION_READINGS: readonly StripReading[] = [
  { label: '52.387° N - 4.646° E' },
  { label: 'LOCAL', value: '14:22', suffix: 'UTC+1' },
];

/**
 * The thin instrument bar under a page's main band: a lit status pip on the
 * left, an optional motto in the middle, and readings on the right.
 *
 * Everything arrives as inputs rather than projected content, for the reason
 * given on `PageHead` — emulated encapsulation does not reach projected markup,
 * so the `.right b` treatment would not apply to a caller's own `<b>`. Owning
 * the markup keeps one bar rendering the same on every page.
 */
@Component({
  selector: 'app-status-strip',
  templateUrl: './status-strip.html',
  styleUrl: './status-strip.css',
})
export class StatusStrip {
  readonly pip = input.required<string>();

  /** Centre motto. Home has none; the contacts console reads TYPE · TUNE · TRANSMIT. */
  readonly center = input<string>();

  readonly readings = input<readonly StripReading[]>([]);
}
