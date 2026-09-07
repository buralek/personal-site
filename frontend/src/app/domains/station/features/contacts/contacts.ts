import { Component } from '@angular/core';

import { PageHead } from '@station/shared/components/page-head/page-head';
import {
  STATION_READINGS,
  StatusStrip,
} from '@station/shared/components/status-strip/status-strip';
import cometSprite from './assets/head-comet.svg';
import { ChannelPatch } from './channel-patch/channel-patch';
import { SignalRouting } from './signal-routing/signal-routing';
import { TransmissionComposer } from './transmission-composer/transmission-composer';

/**
 * The station's transmission console: the page behind nav item 04, where a
 * reader picks a return channel or types a message.
 *
 * Chassis only, like the control panel on Home. The plate, its head, the two
 * columns and the routing strip beneath them are furniture that draws before
 * anything is fetched; the console itself is filled by the components that sit
 * in `.tc-grid`.
 */
@Component({
  selector: 'app-contacts',
  imports: [ChannelPatch, PageHead, SignalRouting, StatusStrip, TransmissionComposer],
  templateUrl: './contacts.html',
  styleUrls: ['../../shared/styles/panel.css', './contacts.css'],
})
export class Contacts {
  protected readonly comet = cometSprite;

  protected readonly readings = STATION_READINGS;
}
