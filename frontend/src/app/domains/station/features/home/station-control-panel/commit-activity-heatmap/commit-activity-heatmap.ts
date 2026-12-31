import { DecimalPipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';

/** One row per day of the week — the grid's height, whatever its width. */
const HEATMAP_ROWS = 7;

/** The rows' labels, Sunday first. Every other row, as GitHub prints them. */
const DAY_LABELS = ['', 'MON', '', 'WED', '', 'FRI', ''];

/**
 * Month names as the console prints them. A fixed table rather than
 * `toLocaleString`, so the screen reads the same on every machine — this is
 * stencilled panel lettering, not localised prose.
 */
const MONTHS = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC'];

/**
 * GitHub contributions as a heat grid, with the totals printed around it.
 *
 * The mock draws no grid: its heat area is an empty `<div>` filled at runtime
 * by an inline script with pseudo-random cells. Here the cells come from the
 * payload, so the page shows the station's activity rather than a browser's
 * idea of them.
 *
 * It reads its own slice off the panel's service rather than taking it as an
 * input, so the plate's template names the instrument and nothing else. That
 * is not a second fetch: the service is a root singleton holding one
 * `httpResource`, so all four instruments read the response the panel already
 * asked for.
 */
@Component({
  selector: 'app-commit-activity-heatmap',
  imports: [DecimalPipe],
  templateUrl: './commit-activity-heatmap.html',
  styleUrls: [
    '../../../../core/styles/screen.css',
    '../../../../core/styles/controls.css',
    './commit-activity-heatmap.css',
  ],
})
export class CommitActivityHeatmap {
  private readonly controlPanelsService = inject(ControlPanelsApiService);

  /**
   * `undefined` until the panel's request lands, and `null` when the backend
   * could not read GitHub. Like the CRT beside it this is
   * a screen, so it prints its own silence rather than being taken down — an
   * unlit screen and a broken one look the same.
   */
  protected readonly commitActivity = computed(
    () => this.controlPanelsService.panel()?.commit_activity,
  );

  protected readonly dayLabels = DAY_LABELS;

  /**
   * The cells cut into weeks, one column each. The payload holds whole weeks
   * from Sunday to Saturday, so every row is one weekday.
   */
  protected readonly weeks = computed(() => {
    const cells = this.commitActivity()?.heatmap ?? [];

    return Array.from({ length: Math.ceil(cells.length / HEATMAP_ROWS) }, (_, week) =>
      cells.slice(week * HEATMAP_ROWS, (week + 1) * HEATMAP_ROWS),
    );
  });

  /**
   * The months the grid covers, as `JUN - AUG`, or one month's name when it
   * does not span two.
   *
   * Counted off the cells, on one assumption stated here because the payload
   * cannot state it: the last column is the current week. The endpoint sends intensities
   * with no dates attached, and a window carried beside them would be a second
   * claim about the same data — which is how the design ended up labelling an
   * 18-column grid `52W`.
   */
  protected readonly window = computed(() => {
    const weeks = this.weeks().length;

    if (weeks === 0) {
      return '';
    }

    const today = new Date();
    const start = new Date(today);
    start.setDate(start.getDate() - start.getDay() - (weeks - 1) * HEATMAP_ROWS);

    const from = MONTHS[start.getMonth()];
    const to = MONTHS[today.getMonth()];

    return from === to ? to : `${from} - ${to}`;
  });
}
