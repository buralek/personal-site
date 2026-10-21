import { Component } from '@angular/core';

import { HeadStat, PageHead } from '@station/core/components/page-head/page-head';
import { StatusStrip } from '@station/core/components/status-strip/status-strip';

/**
 * The star atlas: the page behind nav item 03, where each hobby is drawn as a
 * small constellation on a chart of its own.
 *
 * The strip reports nothing on its right. The station's coordinates and clock
 * are facts about where the station stands, and this page is looking up, so
 * there is no reading here that belongs to it.
 */
@Component({
  selector: 'app-hobbies',
  imports: [PageHead, StatusStrip],
  templateUrl: './hobbies.html',
  styleUrl: './hobbies.css',
})
export class Hobbies {
  /**
   * The figures beside the heading. `ZENITH` and `SKY` are the observatory's
   * own copy, facts about tonight's sky rather than about any hobby.
   */
  protected readonly stats: readonly HeadStat[] = [
    { label: 'CHARTED', value: '09' },
    { label: 'BRIGHTEST', value: 'D20 m1.5' },
    { label: 'ZENITH', value: '22:14' },
    { label: 'SKY', value: 'CLEAR' },
  ];

  protected readonly constellations = '9 CONSTELLATIONS · ALL ABOVE THE HORIZON';
}
