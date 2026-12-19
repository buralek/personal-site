import { EMPTY_SKY, HOBBY_SKIES, HobbySkyArt, HobbySkyId, skyFor } from './hobbies-sky-catalog';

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

describe('EMPTY_SKY', () => {
  it('is no hobby sky: outside the catalog, with its own asset', () => {
    const sprites = Object.values(HOBBY_SKIES).map((sky) => sky.sprite);

    expect(Object.values(HOBBY_SKIES)).not.toContain(EMPTY_SKY);
    expect(sprites).not.toContain(EMPTY_SKY.sprite);
  });

  it('keeps the size every hobby sky has, so a chart keeps its shape', () => {
    expect([EMPTY_SKY.width, EMPTY_SKY.height]).toEqual([400, 280]);
  });
});

describe('skyFor', () => {
  it("returns a known id's own sky", () => {
    expect(skyFor('reading')).toBe(HOBBY_SKIES['reading']);
  });

  it('returns the empty sky for an id the catalog does not know', () => {
    expect(skyFor('no-such-sky')).toBe(EMPTY_SKY);
  });

  it('does not mistake an inherited property name for a catalog id', () => {
    expect(skyFor('toString')).toBe(EMPTY_SKY);
  });
});
