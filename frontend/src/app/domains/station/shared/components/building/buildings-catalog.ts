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

/**
 * What a building *is*, independent of any page that draws it: identity and
 * artwork, so the medium can change without touching consumers, plus the
 * artwork's own box so a consumer can scale it without guessing proportions.
 *
 * Deliberately holds no scene coordinates — where a building sits is a fact
 * about a scene, and belongs to whichever page owns that scene.
 */
export interface BuildingArt {
  id: BuildingId;
  name: string;
  sprite: string;
  /** The artwork's natural size, taken from its asset's `viewBox`. */
  width: number;
  height: number;
}

/**
 * Keyed rather than ordered: this is the set of buildings that exist, not a
 * draw list. A scene declares its own membership and z-order.
 */
export const BUILDINGS: Readonly<Record<BuildingId, BuildingArt>> = {
  warehouse: {
    id: 'warehouse',
    name: 'Warehouse',
    sprite: warehouseSprite,
    width: 224,
    height: 180,
  },
  'order-entry-needle': {
    id: 'order-entry-needle',
    name: 'Order Entry Needle',
    sprite: orderEntryNeedleSprite,
    width: 160,
    height: 195,
  },
  'main-glass-dome': {
    id: 'main-glass-dome',
    name: 'Main Glass Dome',
    sprite: mainGlassDomeSprite,
    width: 224,
    height: 181,
  },
  'energy-management-system': {
    id: 'energy-management-system',
    name: 'Energy Management System',
    sprite: energyManagementSystemSprite,
    width: 212,
    height: 127,
  },
  'geodesic-survey-vessel': {
    id: 'geodesic-survey-vessel',
    name: 'Geodesic Survey Vessel',
    sprite: geodesicSurveyVesselSprite,
    width: 184,
    height: 136.6,
  },
};
