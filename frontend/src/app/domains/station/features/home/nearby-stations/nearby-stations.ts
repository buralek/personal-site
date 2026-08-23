import { Component, computed, inject } from '@angular/core';

import { ContactsApiService } from '@station/core/data-access/contacts/contacts-api.service';

/**
 * Contact card sitting in the home page's right-hand frame. The frame itself
 * is a reserved slot for a future interactive feature (a UFO mini-game was
 * the intent in the design mock); these contact links are the placeholder
 * that occupies it until then, so expect the content — not the frame — to
 * change.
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
  private readonly contactsService = inject(ContactsApiService);

  protected readonly contacts = this.contactsService.contacts.value;

  protected readonly failed = computed(() => this.contactsService.contacts.error() !== undefined);
}
