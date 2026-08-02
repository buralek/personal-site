import { Component } from '@angular/core';

/**
 * Attribute selector on `<g>` rather than an element selector: an element the
 * SVG spec doesn't recognise is skipped along with its whole subtree, so an
 * `<app-*>` host renders nothing inside an `<svg>`. Draws at a local origin
 * (0,0 = centre of the ground line) — the consumer supplies the transform.
 */
@Component({
  selector: 'g[appEnergyManagementSystem]',
  templateUrl: './energy-management-system.html',
})
export class EnergyManagementSystem {}
