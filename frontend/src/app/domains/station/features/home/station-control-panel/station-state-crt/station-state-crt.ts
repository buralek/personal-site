import { Component, computed, inject } from '@angular/core';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';

/**
 * What the station is working on right now, printed on a CRT screen.
 *
 * Plain HTML and CSS: every line is text, and the only thing the design draws
 * rather than writes — the screen's glow and its scanlines — is a gradient and
 * a repeating overlay, so nothing here is artwork.
 *
 * It reads its own slice off the panel's service rather than taking it as an
 * input, so the plate's template names the instrument and nothing else. That
 * is not a second fetch: the service is a root singleton holding one
 * `httpResource`, so all four instruments read the response the panel already
 * asked for.
 */
@Component({
  selector: 'app-station-state-crt',
  templateUrl: './station-state-crt.html',
  styleUrls: [
    '../../../../core/styles/screen.css',
    '../../../../core/styles/controls.css',
    './station-state-crt.css',
  ],
})
export class StationStateCrt {
  private readonly controlPanelsService = inject(ControlPanelsApiService);

  /**
   * `undefined` until the panel's request lands, and `null` when the backend
   * could not read GitHub. A screen is the one instrument
   * that can say so itself — it prints `SIGNAL LOST` where its readout goes,
   * rather than being taken down the way a dial with no needle has to be.
   */
  protected readonly stationState = computed(
    () => this.controlPanelsService.panel()?.station_state,
  );
}
