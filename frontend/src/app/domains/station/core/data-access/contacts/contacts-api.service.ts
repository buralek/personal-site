import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';
import { Contact, ContactsResponse } from './model/contact.model';

/** Single place the path is spelled, so the mock responder can't drift from it. */
export const CONTACTS_PATH = '/contacts';

/**
 * The station's contact channels, fetched rather than hardcoded: an address is
 * a fact about a person, not about a page, and it changes independently of any
 * template that renders it.
 *
 * A separate endpoint from the control panel's `/control-panels` on purpose —
 * station data is live and short-lived, contacts are near-static, and a
 * rate-limit blip upstream must not take the contact card down with it. Each
 * endpoint's client sits in its own folder beside this one, named for the URL
 * segment it serves.
 */
@Service()
export class ContactsApiService {
  private readonly url = injectApiUrl(CONTACTS_PATH);

  /**
   * `defaultValue` so consumers can iterate in every state — while loading and
   * after a failure the list is simply empty, and the card's frame never has
   * to reserve space for an `undefined`.
   *
   * Public because the error state belongs to the consumer: the card decides
   * what a failed fetch looks like, and reads `error()` here to know.
   */
  readonly resource = httpResource<ContactsResponse>(() => this.url, {
    defaultValue: { contacts: [] },
  });

  /**
   * The channels themselves, with the envelope stripped. Unwrapped here rather
   * than in each consumer, so the wire's envelope never reaches a
   * template.
   */
  readonly contacts = computed<Contact[]>(() =>
    // `value()` throws once the resource has failed, so the guard keeps the
    // list empty instead.
    this.resource.hasValue() ? this.resource.value().contacts : [],
  );
}
