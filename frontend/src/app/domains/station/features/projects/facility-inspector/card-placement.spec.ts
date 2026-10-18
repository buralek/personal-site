import { Box, placeCard } from './card-placement';

/** The map band at its design size, and a card of the size ours renders at. */
const BAND = { width: 1440, height: 760 };
const CARD = { width: 400, height: 620 };
const HEAD = 75;

/** A structure somewhere on the map, 130×150 unless a case says otherwise. */
function structure(overrides: Partial<Box> = {}): Box {
  return { x: 300, y: 200, width: 130, height: 150, ...overrides };
}

describe('placeCard', () => {
  it('opens to the right of the structure when there is room', () => {
    const placed = placeCard(structure(), BAND, CARD, HEAD);

    // 300 + 130 + a 20px gap.
    expect(placed.side).toBe('right');
    expect(placed.left).toBe(450);
  });

  it('flips to the left when the card would cross the map edge', () => {
    // 1100 + 130 + 20 + 400 = 1650, past the band's 1440 less its 16px inset.
    const placed = placeCard(structure({ x: 1100 }), BAND, CARD, HEAD);

    expect(placed.side).toBe('left');
    expect(placed.left).toBe(680); // 1100 - 400 - 20
  });

  it('centres over the structure when neither side fits', () => {
    // A band barely wider than the card: there is no room either side, so the
    // card covers the thing it describes rather than hanging off the map.
    const narrow = { width: 460, height: 760 };
    const placed = placeCard(structure({ x: 200, width: 60 }), narrow, CARD, HEAD);

    expect(placed.left).toBeGreaterThanOrEqual(16);
    expect(placed.left + CARD.width).toBeLessThanOrEqual(narrow.width - 16);
  });

  it('never lets the card cross either side of the map', () => {
    // Sweeps a structure across the whole band — the assertion that would
    // catch an off-by-one in any of the three branches above.
    for (let x = -50; x <= BAND.width + 50; x += 10) {
      const placed = placeCard(structure({ x }), BAND, CARD, HEAD);

      expect(placed.left).toBeGreaterThanOrEqual(16);
      expect(placed.left + CARD.width).toBeLessThanOrEqual(BAND.width - 16);
    }
  });

  it('centres the card on the structure vertically', () => {
    // Structure spans 300..450, centre 375; a 620-tall card centres at 65 —
    // above the chrome, so it is pushed down to the floor instead.
    const placed = placeCard(structure({ y: 300, height: 150 }), BAND, CARD, HEAD);

    expect(placed.top).toBe(84);
  });

  it('keeps the card clear of the map chrome and the bottom edge', () => {
    for (let y = -40; y <= BAND.height + 40; y += 10) {
      const placed = placeCard(structure({ y }), BAND, CARD, HEAD);

      expect(placed.top).toBeGreaterThanOrEqual(84);
      expect(placed.top + CARD.height).toBeLessThanOrEqual(BAND.height - 16);
    }
  });

  it('pins a card too tall for the band near the top', () => {
    // Both bounds cannot hold at once. The head stays readable and the
    // overflow falls off the bottom, where the card carries least.
    const tall = { width: 400, height: 900 };
    const placed = placeCard(structure(), BAND, tall, HEAD);

    expect(placed.top).toBe(8);
  });

  it('aims the nub at the structure', () => {
    // Structure 200..350, centre 275; card top 84, so the nub sits at
    // 275 - 84 - 9 within the card.
    const placed = placeCard(structure(), BAND, CARD, HEAD);

    expect(placed.nubTop).toBe(182);
  });

  it('holds the nub inside the card at both extremes', () => {
    const high = placeCard(structure({ y: -400 }), BAND, CARD, HEAD);
    const low = placeCard(structure({ y: 1200 }), BAND, CARD, HEAD);

    expect(high.nubTop).toBe(14);
    expect(low.nubTop).toBe(CARD.height - 26);
  });

  it('colours the nub by the band of the card it meets', () => {
    // Against the navy head near the top, against the cream body below it.
    const atHead = placeCard(structure({ y: -400 }), BAND, CARD, HEAD);
    const atBody = placeCard(structure(), BAND, CARD, HEAD);

    expect(atHead.nubOnHead).toBe(true);
    expect(atBody.nubOnHead).toBe(false);
  });
});
