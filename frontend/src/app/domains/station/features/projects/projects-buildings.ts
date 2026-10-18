import { BuildingId } from '@station/core/components/building/buildings-catalog';

/**
 * The design-unit box every number in PROJECT_STRUCTURES is expressed in.
 * Consumers convert to percentages of the rendered scene, so the placements
 * below stay readable against the artwork instead of being pre-divided into
 * fractions.
 */
export const PROJECTS_SCENE = { width: 1440, height: 760 };

/** Where one structure stands inside the surface map's coordinate space. */
export interface StructurePlacement {
  id: BuildingId;
  x: number;
  y: number;
  width: number;
  height: number;
  /**
   * Draw this structure's tag inside its footprint instead of above it.
   *
   * For a structure that is mostly mast, a tag above the box floats in empty
   * sky far from the thing it names. Placement data rather than a rule in the
   * pad, because which structures are shaped that way is a fact about this
   * scene's artwork, and the pad should not have to know one building from
   * another.
   */
  tagInside?: boolean;
}

/**
 * Where the seven structures stand on the Tharsis surface, in the map's
 * 1440×760 coordinates. These numbers describe this scene only — the catalog
 * stays free of them so other pages can place the same buildings on their own
 * terms.
 *
 * Each box is the sprite's own bounding box, measured from the artwork rather
 * than drawn by hand: the sprite *is* the click target now, so its footprint
 * and its hit area are the same rectangle. `width`/`height` therefore equal
 * each sprite's natural size — stated explicitly anyway, so a later reader can
 * see that they are uniform rather than having to check.
 *
 * The `y` values carry no offset. The terrain asset's own `viewBox` starts 40
 * units down, which is where the scene's lift lives; a structure placed at
 * these coordinates lands on the ground drawn for it.
 *
 * Ordered as the colony is numbered. Nothing depends on that — each structure
 * is matched to its facility by `id`.
 */
export const PROJECT_STRUCTURES: StructurePlacement[] = [
  {
    id: 'signal-relay-tower',
    x: 308.7,
    y: 192.5,
    width: 126.6,
    height: 151.8,
  },
  {
    // 227 units tall and mostly mast, so its tag sits over the tower.
    id: 'order-entry-needle',
    x: 830.3,
    y: 343.3,
    width: 131.4,
    height: 227.4,
    tagInside: true,
  },
  {
    id: 'cards-vault-garage',
    x: 959.5,
    y: 220.3,
    width: 173,
    height: 111.5,
  },
  {
    // Starts 30 units above the design's hand-drawn pad: this box includes the
    // signal arcs over the roof, which that pad cut off.
    id: 'warehouse',
    x: 1031.55,
    y: 382.75,
    width: 204.9,
    height: 145.1,
  },
  {
    id: 'energy-management-system',
    x: 495.3,
    y: 473.5,
    width: 110.8,
    height: 108,
  },
  {
    id: 'geodesic-survey-vessel',
    x: 124.7,
    y: 331.3,
    width: 158.6,
    height: 123,
  },
  {
    id: 'main-glass-dome',
    x: 640.1,
    y: 260.73,
    width: 171.8,
    height: 148.37,
  },
];
