import { Component, computed, inject } from '@angular/core';

import { ContactsApiService } from '@station/core/data-access/contacts/contacts-api.service';

/**
 * Contact card sitting in the home page's right-hand frame. The frame itself
 * is a reserved slot for a future interactive feature (a UFO mini-game was
 * the intent in the design mock); these contact links are the placeholder
 * that occupies it until then, so expect the content — not the frame — to
 * change.
 *
 * The links themselves are fetched, never written here: the card shows the
 * station's high-priority live channels, and which those are is the payload's
 * call rather than this template's.
 *
 * The filter lives here and never in `ContactsApiService`. A service that
 * pre-filtered would starve the contacts console — the other consumer of the
 * same endpoint — of the channels it exists to show.
 */
@Component({
  selector: 'app-nearby-stations',
  host: { 'aria-label': 'Reserved slot — future interactive' },
  templateUrl: './nearby-stations.html',
  styleUrl: './nearby-stations.css',
})
export class NearbyStations {
  private readonly contactsService = inject(ContactsApiService);

  /**
   * Only what the station wants on its landing page, and only what is
   * answering: an `OFF` channel has no rendering here, and this card is a
   * summary rather than the full patch.
   */
  protected readonly contacts = computed(() =>
    this.contactsService
      .contacts()
      .filter((contact) => contact.high_priority && contact.state === 'LIVE'),
  );

  protected readonly failed = computed(() => this.contactsService.resource.error() !== undefined);
}
