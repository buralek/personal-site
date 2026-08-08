import { Component, computed, inject } from '@angular/core';

import { ContactsService } from '../../../shared/contacts/contacts.service';

/**
 * Contact card sitting in the hero's right-hand frame. The frame itself is a
 * reserved slot for a future interactive feature (a UFO mini-game was the
 * intent in the design mock); these contact links are the placeholder that
 * occupies it until then, so expect the content — not the frame — to change.
 *
 * The links themselves are fetched, never written here: the card renders
 * whatever the backend says the channels are.
 */
@Component({
  selector: 'app-nearby-stations',
  host: { 'aria-label': 'Reserved slot — future interactive' },
  templateUrl: './nearby-stations.html',
  styleUrl: './nearby-stations.css',
})
export class NearbyStations {
  private readonly contactsService = inject(ContactsService);

  /**
   * Whether a link opens a new tab is a view decision, so it is derived here
   * rather than carried in the payload: off-site profiles get a new tab, while
   * `mailto:` hands off to the reader's mail client and must not.
   */
  protected readonly contacts = computed(() =>
    this.contactsService.contacts.value().map((contact) => ({
      ...contact,
      external: !contact.href.startsWith('mailto:'),
    })),
  );

  protected readonly failed = computed(() => this.contactsService.contacts.error() !== undefined);
}
