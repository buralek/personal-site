import { BUILDINGS, BuildingArt, BuildingId, BuildingView } from './buildings-catalog';

describe('BUILDINGS catalog', () => {
  const entries = Object.entries(BUILDINGS) as [BuildingId, BuildingArt][];

  /** Both views, named, so a failure says which drawing is wrong. */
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
    // The point of two required views: a building added for one page but not
    // drawn for the other fails here rather than rendering a hole on whichever
    // page wanted the missing drawing.
    for (const [id, art] of entries) {
      for (const [view, drawing] of views(art)) {
        expect(typeof drawing.sprite)
          .withContext(`${id}.${view}.sprite`)
          .toBe('string');
        expect(drawing.sprite.length).withContext(`${id}.${view}.sprite`).toBeGreaterThan(0);
        expect(drawing.width).withContext(`${id}.${view}.width`).toBeGreaterThan(0);
        expect(drawing.height).withContext(`${id}.${view}.height`).toBeGreaterThan(0);
      }
    }
  });

  it('draws each view from its own asset', () => {
    // Guards a copy-paste between the two view literals, which would otherwise
    // show up only as a card and a map drawing that look oddly alike.
    for (const [id, art] of entries) {
      expect(art.sideView.sprite).withContext(id).not.toBe(art.isometric.sprite);
    }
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
