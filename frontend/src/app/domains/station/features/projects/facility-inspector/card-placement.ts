/**
 * Where the dossier card sits beside the structure it describes.
 *
 * Geometry only, and deliberately a plain function: it is the one part of this
 * page that depends on measured pixels rather than on data, and keeping the
 * arithmetic out of the component is what lets every edge case be asserted
 * instead of eyeballed in a browser.
 *
 * The design's `PAD_LIFT` constant is **not** here. Its pads were drawn 40px
 * above where they sat, so every placement had to subtract that back out; the
 * terrain asset carries that lift in its own `viewBox` now, so a structure's
 * box is already where it appears. Dropping the offset is the point of having
 * folded it in — a magic number in a placement routine is exactly what goes
 * stale when the artwork is redrawn.
 */

/** A rectangle in some container's pixel space. */
export interface Box {
  x: number;
  y: number;
  width: number;
  height: number;
}

export interface CardPlacement {
  left: number;
  top: number;
  /** Which side of the structure the card opens on. */
  side: 'left' | 'right';
  /** The nub's offset down the card's edge, in pixels. */
  nubTop: number;
  /** Whether the nub meets the card's navy head rather than its cream body. */
  nubOnHead: boolean;
}

/** Breathing room between the structure and the card. */
const GAP = 20;
/** How close to the map's edge anything may come. */
const EDGE = 16;
/**
 * The lowest the card's top may go: under the map's own chrome, so a card
 * never covers the compass, the coordinates or the hint.
 */
const MIN_TOP = 84;
/** Half the nub's height — what centres it on the structure. */
const NUB_HALF = 9;
/** How far the nub stays clear of the card's own rounded corners. */
const NUB_INSET = 14;
const NUB_BOTTOM_INSET = 26;

function clamp(value: number, low: number, high: number): number {
  return Math.min(Math.max(value, low), high);
}

/**
 * Places the card beside `structure`, inside `band`.
 *
 * Right of the structure first, flipped left when the card would cross the
 * map's right edge, and centred over the structure when neither side has room
 * — the last of which is a narrow-window case, where the card covers the thing
 * it describes because the alternative is hanging off the map.
 */
export function placeCard(
  structure: Box,
  band: { width: number; height: number },
  card: { width: number; height: number },
  headHeight: number,
): CardPlacement {
  let left = structure.x + structure.width + GAP;
  let side: 'left' | 'right' = 'right';

  if (left + card.width > band.width - EDGE) {
    const flipped = structure.x - card.width - GAP;

    if (flipped >= EDGE) {
      left = flipped;
      side = 'left';
    } else {
      left = structure.x + structure.width / 2 - card.width / 2;
    }
  }

  /**
   * Held inside the map whichever branch chose it. The flip above can still
   * land past the far edge for a structure sitting outside the band, which is
   * unreachable with real placement data and cheap to make impossible.
   */
  left = clamp(left, EDGE, band.width - EDGE - card.width);

  const anchorY = structure.y + structure.height / 2;
  const maxTop = band.height - EDGE - card.height;
  /**
   * A card taller than the room beneath the chrome cannot satisfy both bounds.
   * It is pinned near the top then, so the head stays readable and the overflow
   * falls off the bottom where the card's own content is least load-bearing.
   */
  const top =
    maxTop < MIN_TOP ? Math.max(8, maxTop) : clamp(anchorY - card.height / 2, MIN_TOP, maxTop);

  const nubTop = clamp(anchorY - top - NUB_HALF, NUB_INSET, card.height - NUB_BOTTOM_INSET);

  return {
    left,
    top,
    side,
    nubTop,
    // The nub borrows whichever band of the card it lands against, so it reads
    // as part of the card rather than a triangle stuck to its edge.
    nubOnHead: nubTop < headHeight - NUB_INSET,
  };
}
