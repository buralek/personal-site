import { Component } from '@angular/core';

import backgroundSprite from '@station/shared/components/building/assets/scene-background.svg';
import { Building } from '@station/shared/components/building/building';
import { HOME_BUILDINGS, HOME_SCENE } from './home-buildings';
import { NearbyStations } from './nearby-stations/nearby-stations';
import { StationControlPanel } from './station-control-panel/station-control-panel';

@Component({
  selector: 'app-home',
  imports: [Building, NearbyStations, StationControlPanel],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  protected readonly background = backgroundSprite;
  protected readonly buildings = HOME_BUILDINGS;
  protected readonly scene = HOME_SCENE;
}
