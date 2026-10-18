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

import { BackdropId } from './backdrops-catalog';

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
 * A building drawn from the side, which is the only view with a ground line.
 *
 * Its own type rather than a field on every view: an angled drawing seen from
 * orbit has no baseline to speak of, and an optional number would leave every
 * consumer deciding what its absence means.
 */
export interface BuildingElevation extends BuildingView {
  /**
   * Where the drawing touches the ground, as a fraction of its height from the
   * top — read off the asset's `viewBox`, exactly as the size above is.
   *
   * Every side view is drawn with `y = 0` as its contact line, so this is
   * `-viewBox.minY / viewBox.height`. Usually ~1, because a building's feet are
   * the bottom of its drawing; well under 1 for anything drawn with a part of
   * itself below that line, such as a vessel's hull. A scene plants a building
   * by putting this line on its own.
   */
  baseline: number;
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
  /**
   * Which scene this building stands on when its elevation is drawn.
   *
   * A fact about the building rather than about any page: a survey vessel
   * floats wherever it is shown, and nothing that draws it should have to know
   * that about it.
   */
  backdrop: BackdropId;
  sideView: BuildingElevation;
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
    backdrop: 'ground',
    sideView: { sprite: warehouseSideView, width: 224, height: 180, baseline: 1 },
    isometric: { sprite: warehouseIsometric, width: 204.9, height: 145.1 },
  },
  'order-entry-needle': {
    id: 'order-entry-needle',
    name: 'Order Entry Needle',
    backdrop: 'ground',
    sideView: { sprite: orderEntryNeedleSideView, width: 160, height: 195, baseline: 1 },
    isometric: { sprite: orderEntryNeedleIsometric, width: 131.4, height: 227.4 },
  },
  'main-glass-dome': {
    id: 'main-glass-dome',
    name: 'Main Glass Dome',
    backdrop: 'ground',
    sideView: { sprite: mainGlassDomeSideView, width: 224, height: 181, baseline: 0.939 },
    isometric: { sprite: mainGlassDomeIsometric, width: 171.8, height: 148.37 },
  },
  'energy-management-system': {
    id: 'energy-management-system',
    name: 'Energy Management System',
    backdrop: 'ground',
    sideView: { sprite: energyManagementSystemSideView, width: 212, height: 127, baseline: 0.961 },
    isometric: { sprite: energyManagementSystemIsometric, width: 110.8, height: 108 },
  },
  'geodesic-survey-vessel': {
    id: 'geodesic-survey-vessel',
    name: 'Geodesic Survey Vessel',
    backdrop: 'water',
    sideView: { sprite: geodesicSurveyVesselSideView, width: 184, height: 136.6, baseline: 0.553 },
    isometric: { sprite: geodesicSurveyVesselIsometric, width: 158.6, height: 123 },
  },
  'signal-relay-tower': {
    id: 'signal-relay-tower',
    name: 'Signal Relay Tower',
    backdrop: 'ground',
    sideView: { sprite: signalRelayTowerSideView, width: 92, height: 178, baseline: 0.989 },
    isometric: { sprite: signalRelayTowerIsometric, width: 126.6, height: 151.8 },
  },
  'cards-vault-garage': {
    id: 'cards-vault-garage',
    name: 'Cards Vault Garage',
    backdrop: 'ground',
    sideView: { sprite: cardsVaultGarageSideView, width: 190, height: 125, baseline: 0.992 },
    isometric: { sprite: cardsVaultGarageIsometric, width: 173, height: 111.5 },
  },
};
