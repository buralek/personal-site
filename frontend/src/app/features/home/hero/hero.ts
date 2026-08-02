import { Component } from '@angular/core';

import { CitySilhouette } from '../../../shared/buildings/city-silhouette/city-silhouette';
import { EnergyManagementSystem } from '../../../shared/buildings/energy-management-system/energy-management-system';
import { GeodesicSurveyVessel } from '../../../shared/buildings/geodesic-survey-vessel/geodesic-survey-vessel';
import { MainGlassDome } from '../../../shared/buildings/main-glass-dome/main-glass-dome';
import { OrderEntryNeedle } from '../../../shared/buildings/order-entry-needle/order-entry-needle';
import { Warehouse } from '../../../shared/buildings/warehouse/warehouse';

@Component({
  selector: 'app-hero',
  imports: [
    CitySilhouette,
    OrderEntryNeedle,
    MainGlassDome,
    Warehouse,
    EnergyManagementSystem,
    GeodesicSurveyVessel,
  ],
  templateUrl: './hero.html',
  styleUrl: './hero.css',
})
export class Hero {}
