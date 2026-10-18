import { BACKDROPS } from './backdrops-catalog';
import { BUILDINGS, BuildingArt, BuildingId, BuildingView } from './buildings-catalog';

describe('BUILDINGS catalog', () => {
  const entries = Object.entries(BUILDINGS) as [BuildingId, BuildingArt][];

  /** Both drawings of one building, each named, so a failure can say which. */
  function views(art: BuildingArt): [string, BuildingView][] {
    return [
      ['sideView', art.sideView],
      ['isometric', art.isometric],
    ];
  }

  it('has one entry per selected building', () => {
    expect(entries.length).toBe(7);
  });

  it('keys every entry by its own id', () => {
    for (const [key, art] of entries) {
      expect(art.id).toBe(key);
    }
  });

  it('gives every building both views, each with a sprite and a positive size', () => {
    // The offenders are collected and compared as a list rather than asserted
    // one at a time inside two loops: a bare expectation in there fails with
    // "expected false to be true" and no way to tell which drawing it meant,
    // whereas an empty-list comparison prints exactly what is wrong.
    //
    // What it guards is the point of requiring both views: a building added for
    // one page but never drawn for the other fails here, not as a hole on
    // whichever page wanted the missing drawing.
    const broken = entries.flatMap(([id, art]) =>
      views(art)
        .filter(([, drawing]) => !drawing.sprite || drawing.width <= 0 || drawing.height <= 0)
        .map(([view]) => `${id}.${view}`),
    );

    expect(broken).toEqual([]);
  });

  it('draws each view from its own asset', () => {
    // Guards a copy-paste between the two view literals, which would otherwise
    // show up only as a card and a map drawing that look oddly alike.
    const shared = entries
      .filter(([, art]) => art.sideView.sprite === art.isometric.sprite)
      .map(([id]) => id);

    expect(shared).toEqual([]);
  });

  it('stands every building on a scene the backdrop catalog holds', () => {
    // A building naming a scene that does not exist would draw its elevation
    // against nothing at all.
    const unknown = entries
      .filter(([, art]) => !Object.hasOwn(BACKDROPS, art.backdrop))
      .map(([id]) => id);

    expect(unknown).toEqual([]);
  });

  it('gives every elevation a baseline inside its own drawing', () => {
    // The fraction of the drawing's height at which it touches the ground. At
    // or below 0 there is no building above the line; above 1 the contact line
    // would sit outside the drawing entirely.
    const broken = entries
      .filter(([, art]) => !(art.sideView.baseline > 0 && art.sideView.baseline <= 1))
      .map(([id, art]) => `${id}: ${art.sideView.baseline}`);

    expect(broken).toEqual([]);
  });

  it('carries no scene coordinates', () => {
    // Guards the split: a position is a fact about one page's scene, so it
    // lives with that page. Shared artwork data must stay page-agnostic.
    for (const [, art] of entries) {
      expect('x' in art).toBe(false);
      expect('y' in art).toBe(false);

      for (const [, drawing] of views(art)) {
        expect('x' in drawing).toBe(false);
        expect('y' in drawing).toBe(false);
      }
    }
  });
});
