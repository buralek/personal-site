import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';
import { ControlPanelsResponse } from './model/control-panel.model';

/** Single place the path is spelled, so the mock responder can't drift from it. */
export const CONTROL_PANELS_PATH = '/control-panels';

/**
 * The station's four instrument readings, fetched once for the whole panel.
 *
 * One request behind all four instruments: they are four views of a single
 * moment, and four calls could show four different moments side by side. No
 * instrument injects this service — the panel container reads it and hands
 * each instrument its one field, so a reading can never be fetched twice.
 *
 * A separate endpoint from `/contacts` on purpose — station data is live and
 * short-lived, contacts are near-static, and a rate-limit blip upstream must
 * not take the contact card down with it.
 */
@Service()
export class ControlPanelsApiService {
  private readonly url = injectApiUrl(CONTROL_PANELS_PATH);

  /**
   * No `defaultValue`, unlike `ContactsApiService`. A list has an honest empty
   * value to iterate in every state; a panel does not, and any stand-in object
   * would be invented numbers rendering as though they were measurements.
   *
   * Public because the error state belongs to the consumer: the panel decides
   * what a failed fetch looks like, and reads `error()` here to know.
   */
  readonly resource = httpResource<ControlPanelsResponse>(() => this.url);

  /**
   * The panel itself, `undefined` until the response lands.
   *
   * There is no envelope to strip — the payload *is* the panel — but the
   * `computed` earns its line twice: `resource.value` is writable and must not
   * escape the service, and if an envelope ever appears this is the one place
   * that learns about it.
   */
  readonly panel = computed(() =>
    // `value()` throws once the resource has failed, so the guard keeps the
    // panel undefined instead.
    this.resource.hasValue() ? this.resource.value() : undefined,
  );
}
