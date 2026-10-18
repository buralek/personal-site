import { BACKDROPS, Backdrop, BackdropId } from './backdrops-catalog';

describe('BACKDROPS catalog', () => {
  const entries = Object.entries(BACKDROPS) as [BackdropId, Backdrop][];

  it('keys every entry by its own id', () => {
    for (const [key, backdrop] of entries) {
      expect(backdrop.id).toBe(key);
    }
  });

  it('gives every scene a sprite and a positive natural size', () => {
    const broken = entries
      .filter(([, scene]) => !scene.sprite || scene.width <= 0 || scene.height <= 0)
      .map(([id]) => id);

    expect(broken).toEqual([]);
  });

  it('puts every contact line inside its own drawing', () => {
    // A line at or past an edge would leave a building nothing to stand on, or
    // no sky to stand under — and the planting maths divides by the band below
    // it, so an edge value is the one that fails quietly.
    const outside = entries
      .filter(([, scene]) => scene.contactY <= 0 || scene.contactY >= scene.height)
      .map(([id]) => id);

    expect(outside).toEqual([]);
  });

  it('draws each scene from its own asset', () => {
    // Guards a copy-paste between the two entries, which would otherwise show
    // up only as a vessel apparently moored on dry land.
    const sprites = entries.map(([, scene]) => scene.sprite);

    expect(new Set(sprites).size).toBe(sprites.length);
  });
});
