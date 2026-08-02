import { Component } from '@angular/core';

import { CitySilhouette } from '../../../../shared/buildings/city-silhouette/city-silhouette';

/**
 * Everything in the hero scene that isn't one of the five selected buildings:
 * sky, stars, saucers, ground, harbour water, horizon and wind turbines, plus
 * the city skyline (which also carries the scene's shared gradient defs).
 *
 * Attribute selector on `<g>` rather than an element selector: an element the
 * SVG spec doesn't recognise is skipped along with its whole subtree, so an
 * `<app-*>` host renders nothing inside an `<svg>`. Coordinates are absolute
 * against the hero's `0 0 1440 600` viewBox — this is a backdrop, not a
 * placeable prop, so it takes no transform.
 */
@Component({
  selector: 'g[appSceneBackground]',
  imports: [CitySilhouette],
  templateUrl: './scene-background.html',
})
export class SceneBackground {}