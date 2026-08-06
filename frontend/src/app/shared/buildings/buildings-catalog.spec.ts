import { BUILDINGS, BuildingArt, BuildingId } from './buildings-catalog';

describe('BUILDINGS catalog', () => {
  const entries = Object.entries(BUILDINGS) as [BuildingId, BuildingArt][];

  it('has one entry per selected building', () => {
    expect(entries.length).toBe(5);
  });

  it('keys every entry by its own id', () => {
    for (const [key, art] of entries) {
      expect(art.id).toBe(key);
    }
  });

  it('gives every building a resolved sprite URL and a positive natural size', () => {
    for (const [, art] of entries) {
      expect(typeof art.sprite).toBe('string');
      expect(art.sprite.length).toBeGreaterThan(0);
      expect(art.width).toBeGreaterThan(0);
      expect(art.height).toBeGreaterThan(0);
    }
  });

  it('carries no scene coordinates', () => {
    // Guards the split: a position is a fact about one page's scene, so it
    // lives with that page. Shared artwork data must stay page-agnostic.
    for (const [, art] of entries) {
      expect('x' in art).toBe(false);
      expect('y' in art).toBe(false);
    }
  });
});
