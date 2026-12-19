import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';
import { HobbiesResponseDto } from './model/hobby.dto';
import { HobbiesResponse, Hobby, isChartableHobby } from './model/hobby.model';

/** Single place the path is spelled, so the mock responder can't drift from it. */
export const HOBBIES_PATH = '/hobbies';

/**
 * The hobbies the star atlas charts, fetched rather than hardcoded.
 *
 * What the page prints about them — how many are charted, which is brightest
 * — is derived from this list rather than typed into a template, so a hobby
 * added here cannot leave a count behind contradicting it.
 *
 * This is the one place the wire format is spoken: the response arrives as
 * {@link HobbiesResponseDto} and leaves as {@link Hobby}s, validated.
 */
@Service()
export class HobbiesApiService {
  private readonly url = injectApiUrl(HOBBIES_PATH);

  /**
   * `defaultValue` so consumers can iterate in every state — while loading and
   * after a failure the list is simply empty.
   *
   * `parse` drops a hobby whose sky the catalog cannot draw. Dropping the row
   * rather than failing the resource is deliberate: one bad row costs that one
   * chart, not the whole atlas.
   *
   * `parse` then numbers the kept hobbies by position, so the charts on screen
   * run "01", "02", … without gaps. The backend already sorts the list.
   *
   * Public because the error state belongs to the consumer.
   */
  readonly resource = httpResource<HobbiesResponse>(() => this.url, {
    parse: (raw) => {
      const served = (raw as HobbiesResponseDto | null)?.hobbies ?? [];
      const hobbies = served
        .filter(isChartableHobby)
        .map((hobby, index) => ({ ...hobby, number: chartNumber(index) }));

      return { hobbies };
    },
    defaultValue: { hobbies: [] },
  });

  /** The hobbies themselves, with the envelope stripped. */
  readonly hobbies = computed<Hobby[]>(() =>
    // `value()` throws once the resource has failed, so the guard keeps the
    // list empty instead.
    this.resource.hasValue() ? this.resource.value().hobbies : [],
  );
}

/**
 * The catalogue number of the hobby at a zero-based position: "01" for the
 * first. Padded to two digits, so a hundredth hobby prints "100".
 */
function chartNumber(index: number): string {
  return String(index + 1).padStart(2, '0');
}
