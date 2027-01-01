import { Component, inject } from '@angular/core';

import backgroundSprite from '@station/core/components/building/assets/scene-background.svg';
import { Building } from '@station/core/components/building/building';
import { STATION_READINGS, StatusStrip } from '@station/core/components/status-strip/status-strip';
import { CvsApiService } from '@station/core/data-access/cvs/cvs-api.service';
import { HOME_BUILDINGS, HOME_PHONE_BUILDING, HOME_SCENE } from './home-buildings';
import { NearbyStations } from './nearby-stations/nearby-stations';
import { StationControlPanel } from './station-control-panel/station-control-panel';

function phoneFocusPercent(): string {
  const placement = HOME_BUILDINGS.find((building) => building.id === HOME_PHONE_BUILDING);
  // A phone building missing from the scene centres the canvas as before.
  if (!placement) {
    return '50%';
  }
  return `${((placement.x + placement.width / 2) / HOME_SCENE.width) * 100}%`;
}

@Component({
  selector: 'app-home',
  imports: [Building, NearbyStations, StationControlPanel, StatusStrip],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  private readonly cvsService = inject(CvsApiService);

  protected readonly background = backgroundSprite;
  protected readonly buildings = HOME_BUILDINGS;
  protected readonly scene = HOME_SCENE;
  protected readonly phoneBuilding = HOME_PHONE_BUILDING;

  /**
   * The phone building's centre, as a percentage of the scene width. A phone
   * shifts the canvas by this much, so that centre lands on the hero's centre.
   */
  protected readonly phoneFocus = phoneFocusPercent();

  protected readonly readings = STATION_READINGS;

  protected readonly cvUrl = this.cvsService.downloadUrl;
  protected readonly cvExists = this.cvsService.exists;
}
