import { Component, computed, inject } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';

import { ContactsApiService } from '@station/core/data-access/contacts/contacts-api.service';

/**
 * The console's return-channel list: every way to reach the station, with a
 * lamp saying whether each one is answering.
 *
 * Reads the same `/contacts` resource as the home page's card and, unlike it,
 * filters nothing. That asymmetry is the point of the endpoint: the station
 * marks channels `high_priority` to choose what the landing page carries, and
 * this is the view that shows the rest.
 */
@Component({
  selector: 'app-channel-patch',
  imports: [NgTemplateOutlet],
  styleUrls: ['../../../core/styles/panel.css', './channel-patch.css'],
  templateUrl: './channel-patch.html',
})
export class ChannelPatch {
  private readonly contactsService = inject(ContactsApiService);

  /**
   * The served channels with the questions the template asks already
   * answered, so it neither calls a method per change-detection pass nor
   * spells a payload rule twice.
   *
   * `live`, `linked` and `offSite` are camelCase locals over `snake_case` wire
   * fields, which is correct on both sides: the payload mirrors the JSON, and
   * what a component derives from it is ordinary TypeScript.
   */
  protected readonly channels = computed(() =>
    this.contactsService.contacts().map((contact) => ({
      ...contact,
      live: contact.state === 'LIVE',
      /**
       * A live channel served without an address — one a visitor reaches
       * through the site's own form — has nowhere for a link to go.
       */
      linked: contact.state === 'LIVE' && contact.href !== '',
      /**
       * A profile leaves the site and must open in a new tab; a `mailto:`
       * hands off to a mail client and must not. Decided by the scheme rather
       * than by the channel's id, so a new channel needs no code here.
       */
      offSite: /^https?:/i.test(contact.href),
    })),
  );

  /**
   * Every channel served, not only the answering ones.
   *
   * Derived, never authored: the design prints a number over a list, and a
   * literal there goes stale the moment the payload changes. Counting all of
   * them also keeps the header honest when the patch is empty, where a
   * live-only count would agree with the empty list by coincidence.
   */
  protected readonly openCount = computed(() => this.channels().length);

  protected readonly failed = computed(() => this.contactsService.resource.error() !== undefined);
}
