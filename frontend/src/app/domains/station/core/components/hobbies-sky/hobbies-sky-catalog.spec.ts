import { HOBBY_SKIES, HobbySkyArt, HobbySkyId } from './hobbies-sky-catalog';

describe('HOBBY_SKIES catalog', () => {
  const entries = Object.entries(HOBBY_SKIES) as [HobbySkyId, HobbySkyArt][];

  it('has one entry per hobby', () => {
    expect(entries.length).toBe(9);
  });

  it('keys every entry by its own id', () => {
    for (const [key, sky] of entries) {
      expect(sky.id).toBe(key);
    }
  });

  it('gives every sky a sprite, a name and a positive natural size', () => {
    // Offenders collected as a list, so a failure names the sky it means.
    const broken = entries
      .filter(([, sky]) => !sky.sprite || !sky.name.trim() || sky.width <= 0 || sky.height <= 0)
      .map(([id]) => id);

    expect(broken).toEqual([]);
  });

  it('draws each sky from its own asset', () => {
    // Guards a copy-paste between entries, which would otherwise show up only
    // as two charts with the same constellation.
    const sprites = entries.map(([, sky]) => sky.sprite);

    expect(new Set(sprites).size).toBe(sprites.length);
  });
});
