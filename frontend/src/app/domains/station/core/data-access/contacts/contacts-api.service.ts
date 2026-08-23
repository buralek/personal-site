import { httpResource } from '@angular/common/http';
import { Service } from '@angular/core';

import { Contact } from './model/contact.model';

/** Single place the route is spelled, so the mock responder can't drift from it. */
export const CONTACTS_URL = '/api/contacts';

/**
 * The station's contact channels, fetched rather than hardcoded: an address is
 * a fact about a person, not about a page, and it changes independently of any
 * template that renders it.
 *
 * A separate endpoint from the control panel's `/api/station` on purpose —
 * station data is live and short-lived, contacts are near-static, and a
 * rate-limit blip upstream must not take the contact card down with it. Each
 * endpoint's client sits in its own folder beside this one, named for the URL
 * segment it serves.
 */
@Service()
export class ContactsApiService {
  /**
   * `defaultValue: []` so consumers can iterate in every state — while loading
   * and after a failure the list is simply empty, and the card's frame never
   * has to reserve space for an `undefined`.
   */
  readonly contacts = httpResource<Contact[]>(() => CONTACTS_URL, { defaultValue: [] });
}
