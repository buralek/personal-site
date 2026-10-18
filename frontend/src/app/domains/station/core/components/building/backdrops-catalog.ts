import groundBackdrop from './assets/backdrop/ground-background.svg';
import waterBackdrop from './assets/backdrop/water-background.svg';

export type BackdropId = 'ground' | 'water';

/**
 * The scene a building is drawn against when something shows its elevation.
 *
 * Separate artwork from the buildings themselves, deliberately: a sprite holds
 * one building and no scenery, so the same drawing serves a card here and a
 * horizon on the home page without carrying a sky it does not always want.
 */
export interface Backdrop {
  id: BackdropId;
  sprite: string;
  /** The drawing's natural size, taken from its asset's `viewBox`. */
  width: number;
  height: number;
  /**
   * Where the ground meets the sky, in this drawing's own units.
   *
   * The one number the artwork and its consumer have to agree on: a building
   * is planted with its own baseline on this line. Data rather than a constant
   * in a stylesheet, so replacing a backdrop is replacing a file and this
   * number, and nothing has to be found elsewhere and kept in step.
   */
  contactY: number;
}

/**
 * Keyed rather than ordered: this is the set of scenes that exist, not a draw
 * list. Each building names the one it stands on.
 */
export const BACKDROPS: Readonly<Record<BackdropId, Backdrop>> = {
  ground: {
    id: 'ground',
    sprite: groundBackdrop,
    width: 320,
    height: 250,
    contactY: 195,
  },
  water: {
    id: 'water',
    sprite: waterBackdrop,
    width: 320,
    height: 250,
    contactY: 188,
  },
};
