import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { API_BASE } from '@app/core/config/api';
import { Contact, ContactsResponse } from './model/contact.model';

/** Single place the route is spelled, so the mock responder can't drift from it. */
export const CONTACTS_URL = `${API_BASE}/contacts`;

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
  /**
   * `defaultValue` so consumers can iterate in every state — while loading and
   * after a failure the list is simply empty, and the card's frame never has
   * to reserve space for an `undefined`.
   *
   * Public because the error state belongs to the consumer: the card decides
   * what a failed fetch looks like, and reads `error()` here to know.
   */
  readonly resource = httpResource<ContactsResponse>(() => CONTACTS_URL, {
    defaultValue: { items: [] },
  });

  /**
   * The channels themselves, with the envelope stripped. Unwrapped here rather
   * than in each consumer, so the wire's `items` wrapper never reaches a
   * template.
   */
  readonly contacts = computed<Contact[]>(() => this.resource.value().items);
}
