import { Component, computed, inject } from '@angular/core';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';

/**
 * The station's control panel: a console plate below the status strip holding
 * four instruments.
 *
 * This component owns the panel's one request. No instrument fetches anything
 * of its own — the four are views of a single moment, and four calls could
 * show four different moments side by side — so each instrument takes its
 * reading as an input from here.
 *
 * The chassis is furniture: the plate, its head and the four framed boxes draw
 * while the request is in flight, and only the bodies fill when it lands. That
 * is what keeps the page from reflowing under the reader as data arrives.
 */
@Component({
  selector: 'app-station-control-panel',
  templateUrl: './station-control-panel.html',
  styleUrl: './station-control-panel.css',
})
export class StationControlPanel {
  private readonly controlPanelsService = inject(ControlPanelsApiService);

  /**
   * Rendered once for the whole panel rather than once per instrument: the
   * four share a request, so they can only ever fail together.
   */
  protected readonly failed = computed(
    () => this.controlPanelsService.resource.error() !== undefined,
  );
}
