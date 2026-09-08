import { Component } from '@angular/core';

/** One box in the strip: what handles the message there, and a note about it. */
interface Stage {
  /** The display-type name across the middle of the box. */
  name: string;
  /** The monospace sub-label under it. */
  detail: string;
  /**
   * Your end of the round trip rather than the station's, drawn a shade
   * darker. A flag rather than `$first`/`$last` because what makes those two
   * boxes different is whose they are, not where they sit — a stage added at
   * either end would take the fill for the wrong reason.
   */
  you: boolean;
}

const STAGES: readonly Stage[] = [
  { name: 'YOU', detail: 'INPUT', you: true },
  { name: 'TRANSMIT', detail: 'ENCRYPTED', you: false },
  { name: 'INBOX', detail: 'HAARLEM · STN', you: false },
  { name: 'TRIAGE', detail: '06:00 · 18:00', you: false },
  { name: 'REPLY', detail: '< 72h MEDIAN', you: false },
  { name: 'YOU', detail: 'OUTPUT', you: true },
];

/**
 * The strip under the console: where a message goes after the red key.
 *
 * HTML boxes rather than the design's inline `<svg>`. The labels are text a
 * reader reads, not artwork — inside an `<svg>` they would be unselectable,
 * invisible to find-in-page, awkward to translate, and sized in user units
 * that ignore the reader's own font settings.
 *
 * Marked up as an ordered list because that is what it is: six stages in
 * sequence. It is laid out horizontally by CSS and never hidden from a
 * screen reader — the strip is decorative as a whole, but every word in it
 * is worth reading aloud.
 */
@Component({
  selector: 'app-signal-routing',
  templateUrl: './signal-routing.html',
  styleUrls: ['./signal-routing.css'],
})
export class SignalRouting {
  protected readonly stages = STAGES;
}
