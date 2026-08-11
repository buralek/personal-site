import { Component } from '@angular/core';

import backgroundSprite from '../../shared/buildings/assets/scene-background.svg';
import { Building } from '../../shared/buildings/building/building';
import { HOME_BUILDINGS, HOME_SCENE } from './home-buildings';
import { NearbyStations } from './nearby-stations/nearby-stations';

@Component({
  selector: 'app-home',
  imports: [Building, NearbyStations],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  protected readonly background = backgroundSprite;
  protected readonly buildings = HOME_BUILDINGS;
  protected readonly scene = HOME_SCENE;
}
