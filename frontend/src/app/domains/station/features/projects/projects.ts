import { Component } from '@angular/core';

import { HeadStat, PageHead } from '@station/core/components/page-head/page-head';
import surfaceSprite from './assets/surface.svg';

/**
 * The surface map: the page behind nav item 02, where the station's facilities
 * are staked out across the Tharsis terrain and a reader walks into one.
 *
 * The map is a band of fixed proportions holding a canvas, and the canvas is
 * the scene's coordinate space — the terrain fills it exactly, so a structure
 * placed as a percentage of that canvas lands on the ground drawn for it.
 * Everything in the four corners is chrome around that one surface.
 */
@Component({
  selector: 'app-projects',
  imports: [PageHead],
  templateUrl: './projects.html',
  styleUrl: './projects.css',
})
export class Projects {
  protected readonly surface = surfaceSprite;

  /**
   * The figures beside the heading.
   *
   * `FACILITIES` and `SPAN` describe the projects themselves, so they are
   * counted from the served collection once there is one; they are typed here
   * until then. `REGION` and `SURVEYED` are the map's own copy and stay typed.
   */
  protected readonly stats: readonly HeadStat[] = [
    { label: 'FACILITIES', value: '07' },
    { label: 'REGION', value: 'MONS' },
    { label: 'SURVEYED', value: '100%' },
    { label: 'SPAN', value: '2017 →' },
  ];
}
