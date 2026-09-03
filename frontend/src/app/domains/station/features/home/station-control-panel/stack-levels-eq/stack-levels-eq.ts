import { Component, computed, inject } from '@angular/core';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';

/**
 * Self-rated proficiency per technology, drawn as an equalizer.
 *
 * Plain HTML and CSS: a bar is a box with a height, so nothing here is
 * artwork. The bobbing is decoration with no data behind it and stays in the
 * stylesheet, where a reader who turns motion off can be given a still one.
 *
 * It reads its own slice off the panel's service rather than taking it as an
 * input, so the plate's template names the instrument and nothing else. That
 * is not a second fetch: the service is a root singleton holding one
 * `httpResource`, so all four instruments read the response the panel already
 * asked for.
 */
@Component({
  selector: 'app-stack-levels-eq',
  templateUrl: './stack-levels-eq.html',
  styleUrls: [
    '../../../../shared/styles/screen.css',
    '../../../../shared/styles/controls.css',
    './stack-levels-eq.css',
  ],
})
export class StackLevelsEq {
  private readonly controlPanelsService = inject(ControlPanelsApiService);

  /**
   * `undefined` until the panel's request lands. Like the two screens beside
   * it this one prints its own silence rather than being taken down — an
   * unlit screen and a broken one look the same.
   */
  protected readonly stack = computed(() => this.controlPanelsService.panel()?.stack);

  /**
   * How many channels the equalizer is showing, counted rather than written
   * down: the mock's `6 CH` is a second statement of something the bars
   * already say, and the two would part company the first time a channel is
   * added.
   */
  protected readonly channelCount = computed(() => this.stack()?.channels.length ?? 0);
}
