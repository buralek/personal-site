import { Component } from '@angular/core';

/**
 * Background skyline plus the scene's shared gradient `<defs>`, so every
 * `url(#…)` reference in the hero and in the building components resolves
 * from one place. Attribute selector on `<g>` rather than an element
 * selector: an element the SVG spec doesn't recognise is skipped along with
 * its whole subtree — which would take the `<defs>` down with it.
 */
@Component({
  selector: 'g[appCitySilhouette]',
  templateUrl: './city-silhouette.html',
})
export class CitySilhouette {}
