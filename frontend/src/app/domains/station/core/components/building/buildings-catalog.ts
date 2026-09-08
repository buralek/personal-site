import cardsVaultGarageSideView from './assets/side-view/cards-vault-garage-side-view.svg';
import cardsVaultGarageIsometric from './assets/isometric/cards-vault-garage-isometric.svg';
import energyManagementSystemSideView from './assets/side-view/energy-management-system-side-view.svg';
import energyManagementSystemIsometric from './assets/isometric/energy-management-system-isometric.svg';
import geodesicSurveyVesselSideView from './assets/side-view/geodesic-survey-vessel-side-view.svg';
import geodesicSurveyVesselIsometric from './assets/isometric/geodesic-survey-vessel-isometric.svg';
import mainGlassDomeSideView from './assets/side-view/main-glass-dome-side-view.svg';
import mainGlassDomeIsometric from './assets/isometric/main-glass-dome-isometric.svg';
import orderEntryNeedleSideView from './assets/side-view/order-entry-needle-side-view.svg';
import orderEntryNeedleIsometric from './assets/isometric/order-entry-needle-isometric.svg';
import signalRelayTowerSideView from './assets/side-view/signal-relay-tower-side-view.svg';
import signalRelayTowerIsometric from './assets/isometric/signal-relay-tower-isometric.svg';
import warehouseSideView from './assets/side-view/warehouse-side-view.svg';
import warehouseIsometric from './assets/isometric/warehouse-isometric.svg';

export type BuildingId =
  | 'warehouse'
  | 'order-entry-needle'
  | 'main-glass-dome'
  | 'energy-management-system'
  | 'geodesic-survey-vessel'
  | 'signal-relay-tower'
  | 'cards-vault-garage';

/**
 * One drawing of a building, with the box that drawing was made in.
 *
 * The size travels with the sprite rather than beside it, because the two are
 * only meaningful together: a consumer scaling artwork needs *that* artwork's
 * proportions, and a view swapped without its dimensions would be silently
 * squashed.
 */
export interface BuildingView {
  sprite: string;
  /** The drawing's natural size, taken from its asset's `viewBox`. */
  width: number;
  height: number;
}

/**
 * What a building *is*, independent of any page that draws it: identity and
 * artwork, so the medium can change without touching consumers.
 *
 * Two views, both required. A building is seen from the side when a card
 * describes it and at an angle when it stands on the surface map, and those are
 * two drawings of one thing — so they are keyed by one id rather than split
 * across two catalogs that would have to be kept in step by hand. Requiring
 * both is what makes a half-added building a compile error instead of a hole on
 * whichever page wanted the view nobody supplied.
 *
 * Deliberately holds no scene coordinates — where a building sits is a fact
 * about a scene, and belongs to whichever page owns that scene. Each asset's
 * own `viewBox` starts at the origin for the same reason: artwork that carried
 * the coordinates it was cut from would be read as knowing where it belongs.
 */
export interface BuildingArt {
  id: BuildingId;
  name: string;
  sideView: BuildingView;
  isometric: BuildingView;
}

/**
 * Keyed rather than ordered: this is the set of buildings that exist, not a
 * draw list. A scene declares its own membership and z-order.
 */
export const BUILDINGS: Readonly<Record<BuildingId, BuildingArt>> = {
  warehouse: {
    id: 'warehouse',
    name: 'Warehouse',
    sideView: { sprite: warehouseSideView, width: 224, height: 180 },
    isometric: { sprite: warehouseIsometric, width: 204.9, height: 145.1 },
  },
  'order-entry-needle': {
    id: 'order-entry-needle',
    name: 'Order Entry Needle',
    sideView: { sprite: orderEntryNeedleSideView, width: 160, height: 195 },
    isometric: { sprite: orderEntryNeedleIsometric, width: 131.4, height: 227.4 },
  },
  'main-glass-dome': {
    id: 'main-glass-dome',
    name: 'Main Glass Dome',
    sideView: { sprite: mainGlassDomeSideView, width: 224, height: 181 },
    isometric: { sprite: mainGlassDomeIsometric, width: 171.8, height: 148.37 },
  },
  'energy-management-system': {
    id: 'energy-management-system',
    name: 'Energy Management System',
    sideView: { sprite: energyManagementSystemSideView, width: 212, height: 127 },
    isometric: { sprite: energyManagementSystemIsometric, width: 110.8, height: 108 },
  },
  'geodesic-survey-vessel': {
    id: 'geodesic-survey-vessel',
    name: 'Geodesic Survey Vessel',
    sideView: { sprite: geodesicSurveyVesselSideView, width: 184, height: 136.6 },
    isometric: { sprite: geodesicSurveyVesselIsometric, width: 158.6, height: 123 },
  },
  'signal-relay-tower': {
    id: 'signal-relay-tower',
    name: 'Signal Relay Tower',
    sideView: { sprite: signalRelayTowerSideView, width: 92, height: 178 },
    isometric: { sprite: signalRelayTowerIsometric, width: 126.6, height: 151.8 },
  },
  'cards-vault-garage': {
    id: 'cards-vault-garage',
    name: 'Cards Vault Garage',
    sideView: { sprite: cardsVaultGarageSideView, width: 190, height: 125 },
    isometric: { sprite: cardsVaultGarageIsometric, width: 173, height: 111.5 },
  },
};
