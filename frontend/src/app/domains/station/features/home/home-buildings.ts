import { BuildingId } from '@station/core/components/building/buildings-catalog';

/**
 * The design-unit box every number in HOME_BUILDINGS is expressed in. Consumers
 * convert to percentages of the rendered scene, so the placements below stay
 * readable against the artwork instead of being pre-divided into fractions.
 */
export const HOME_SCENE = { width: 1440, height: 600 };

/** Where one building sits inside a scene's own coordinate space. */
export interface BuildingPlacement {
  id: BuildingId;
  x: number;
  y: number;
  width: number;
  height: number;
}

/**
 * The buildings on Home's horizon, in the scene svg's 1440×600 coordinates and
 * in draw order. These numbers describe this scene only — the catalog stays
 * free of them so other pages can place the same buildings on their own terms.
 */
export const HOME_BUILDINGS: BuildingPlacement[] = [
  {
    id: 'warehouse',
    x: 69.3,
    y: 419.9,
    width: 149.4,
    height: 120.1,
  },
  {
    // Drawn 12% shorter than its 160×195 artwork: the needle's silhouette is
    // designed to read squatter here than its natural proportions. Intentional,
    // not a rounding error — don't "fix" it to a uniform scale.
    id: 'order-entry-needle',
    x: 297.0,
    y: 368.4,
    width: 160.0,
    height: 171.6,
  },
  {
    id: 'main-glass-dome',
    x: 515.0,
    y: 285.0,
    width: 336.0,
    height: 271.5,
  },
  {
    id: 'energy-management-system',
    x: 909.0,
    y: 418.0,
    width: 212.0,
    height: 127.0,
  },
  {
    id: 'geodesic-survey-vessel',
    x: 1204.0,
    y: 464.4,
    width: 184.0,
    height: 136.6,
  },
];

/**
 * The one building a phone draws. A phone shows about 384 of the scene's 1440
 * units, so it centres on this building and hides the rest.
 */
export const HOME_PHONE_BUILDING: BuildingId = 'main-glass-dome';
