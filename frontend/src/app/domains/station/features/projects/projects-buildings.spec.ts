import { BUILDINGS } from '@station/core/components/building/buildings-catalog';

import { PROJECT_STRUCTURES, PROJECTS_SCENE } from './projects-buildings';

describe('PROJECT_STRUCTURES', () => {
  it('places every building the catalog holds, once', () => {
    // The map is the whole colony: a building in the catalog with no placement
    // is a facility that can never be drawn, and two placements for one
    // building would stack two sprites on one plot.
    const placed = PROJECT_STRUCTURES.map((structure) => structure.id).sort();

    expect(placed).toEqual(Object.keys(BUILDINGS).sort());
  });

  it("draws each structure at its artwork's own size", () => {
    // No structure on this map is deliberately squashed, unlike the home
    // page's needle. Stated as data and checked here, so a later reader does
    // not have to compare fourteen numbers by hand to find that out.
    const distorted = PROJECT_STRUCTURES.filter((structure) => {
      const art = BUILDINGS[structure.id].isometric;

      return structure.width !== art.width || structure.height !== art.height;
    }).map((structure) => structure.id);

    expect(distorted).toEqual([]);
  });

  it('keeps every structure inside the scene box', () => {
    // Catches a mistyped coordinate here rather than as a visual hunt for the
    // sprite that wandered off the terrain.
    const outside = PROJECT_STRUCTURES.filter(
      (structure) =>
        structure.x < 0 ||
        structure.y < 0 ||
        structure.x + structure.width > PROJECTS_SCENE.width ||
        structure.y + structure.height > PROJECTS_SCENE.height,
    ).map((structure) => structure.id);

    expect(outside).toEqual([]);
  });

  it('carries the scene box the terrain was drawn in', () => {
    // The placements are meaningless against any other box; the terrain
    // asset's own viewBox is 1440×760.
    expect(PROJECTS_SCENE).toEqual({ width: 1440, height: 760 });
  });
});
