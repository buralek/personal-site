import { BUILDINGS } from './buildings-manifest';

describe('BUILDINGS manifest', () => {
  it('has one entry per selected building', () => {
    expect(BUILDINGS.length).toBe(5);
  });

  it('gives every building a unique id and a resolved sprite URL', () => {
    const ids = BUILDINGS.map((b) => b.id);
    expect(new Set(ids).size).toBe(ids.length);
    for (const building of BUILDINGS) {
      expect(typeof building.sprite).toBe('string');
      expect(building.sprite.length).toBeGreaterThan(0);
    }
  });
});
