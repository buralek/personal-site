import { Component } from '@angular/core';

/**
 * Contact card sitting in the hero's right-hand frame. The frame itself is a
 * reserved slot for a future interactive feature (a UFO mini-game was the
 * intent in the design mock); these contact links are the placeholder that
 * occupies it until then, so expect the content — not the frame — to change.
 */
@Component({
  selector: 'app-nearby-stations',
  host: { 'aria-label': 'Reserved slot — future interactive' },
  templateUrl: './nearby-stations.html',
  styleUrl: './nearby-stations.css',
})
export class NearbyStations {}
