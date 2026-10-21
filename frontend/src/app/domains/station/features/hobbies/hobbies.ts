import { Component, computed, inject } from '@angular/core';

import { HeadStat, PageHead } from '@station/core/components/page-head/page-head';
import { StatusStrip } from '@station/core/components/status-strip/status-strip';
import { HobbiesApiService } from '@station/core/data-access/hobbies/hobbies-api.service';
import { Hobby } from '@station/core/data-access/hobbies/model/hobby.model';
import { StarChart } from './star-chart/star-chart';

/**
 * The star atlas: the page behind nav item 03, where each hobby is drawn as a
 * small constellation on a chart of its own.
 *
 * The strip reports nothing on its right. The station's coordinates and clock
 * are facts about where the station stands, and this page is looking up, so
 * there is no reading here that belongs to it.
 *
 * What the page says about the hobbies is counted from what it was served, and
 * each figure reads empty-safe: with nothing served the head shows `00` and a
 * dash, and the strip `0 CONSTELLATIONS` — which is what a reader sees when
 * the endpoint is down.
 */
@Component({
  selector: 'app-hobbies',
  imports: [PageHead, StarChart, StatusStrip],
  templateUrl: './hobbies.html',
  styleUrl: './hobbies.css',
})
export class Hobbies {
  private readonly api = inject(HobbiesApiService);

  protected readonly hobbies = this.api.hobbies;

  /** Zero-padded to two digits, so it reads `09` as the design does. */
  private readonly chartedCount = computed(() => String(this.hobbies().length).padStart(2, '0'));

  /**
   * The hobby with the lowest magnitude, which is the brightest star.
   *
   * On a tie the first in payload order wins: the comparison is strict, so a
   * later hobby has to be brighter to take over. A dash when nothing was
   * served, rather than `undefined m undefined`.
   */
  private readonly brightest = computed(() => {
    const brightest = this.hobbies().reduce<Hobby | undefined>(
      (best, hobby) => (best === undefined || hobby.magnitude < best.magnitude ? hobby : best),
      undefined,
    );

    return brightest ? `${brightest.full_name} m${brightest.magnitude}` : '—';
  });

  /**
   * The figures beside the heading.
   *
   * `CHARTED` and `BRIGHTEST` describe the hobbies, so they are counted from
   * what was served. `ZENITH` and `SKY` are the observatory's own copy, facts
   * about tonight's sky rather than about any hobby, and stay written here.
   */
  protected readonly stats = computed<readonly HeadStat[]>(() => [
    { label: 'CHARTED', value: this.chartedCount() },
    { label: 'BRIGHTEST', value: this.brightest() },
    { label: 'ZENITH', value: '22:14' },
    { label: 'SKY', value: 'CLEAR' },
  ]);

  /**
   * In digits, unlike the lede's "Nine": the strip is an instrument readout,
   * and a readout counts what it was given.
   */
  protected readonly constellations = computed(
    () => `${this.hobbies().length} CONSTELLATIONS · ALL ABOVE THE HORIZON`,
  );
}
