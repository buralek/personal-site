import energyManagementSystemSprite from './assets/energy-management-system.svg';
import geodesicSurveyVesselSprite from './assets/geodesic-survey-vessel.svg';
import mainGlassDomeSprite from './assets/main-glass-dome.svg';
import orderEntryNeedleSprite from './assets/order-entry-needle.svg';
import warehouseSprite from './assets/warehouse.svg';

export type BuildingId =
  | 'warehouse'
  | 'order-entry-needle'
  | 'main-glass-dome'
  | 'energy-management-system'
  | 'geodesic-survey-vessel';

/** Placement and identity live here so the artwork's medium can change without touching this file. */
export interface BuildingSprite {
  id: BuildingId;
  name: string;
  sprite: string;
  x: number;
  y: number;
  width: number;
  height: number;
}

export const BUILDINGS: BuildingSprite[] = [
  {
    id: 'warehouse',
    name: 'Warehouse',
    sprite: warehouseSprite,
    x: 69.3,
    y: 419.9,
    width: 149.4,
    height: 120.1,
  },
  {
    id: 'order-entry-needle',
    name: 'Order Entry Needle',
    sprite: orderEntryNeedleSprite,
    x: 297.0,
    y: 368.4,
    width: 160.0,
    height: 171.6,
  },
  {
    id: 'main-glass-dome',
    name: 'Main Glass Dome',
    sprite: mainGlassDomeSprite,
    x: 515.0,
    y: 285.0,
    width: 336.0,
    height: 271.5,
  },
  {
    id: 'energy-management-system',
    name: 'Energy Management System',
    sprite: energyManagementSystemSprite,
    x: 909.0,
    y: 418.0,
    width: 212.0,
    height: 127.0,
  },
  {
    id: 'geodesic-survey-vessel',
    name: 'Geodesic Survey Vessel',
    sprite: geodesicSurveyVesselSprite,
    x: 1204.0,
    y: 464.4,
    width: 184.0,
    height: 136.6,
  },
];
