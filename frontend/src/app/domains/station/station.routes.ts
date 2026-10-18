import { Routes } from '@angular/router';

import { Home } from './features/home/home';

/**
 * The station's pages, mounted at the site root by `app.routes.ts`.
 *
 * Exported as a plain array and imported statically, not behind
 * `loadChildren`: `Home` is the landing page and must stay in the initial
 * bundle. Lazy loading is decided per route below, exactly as it was when
 * these four lived in `app.routes.ts` — a domain-level `loadChildren` would
 * quietly pull Home out of the initial bundle along with the rest.
 */
export const stationRoutes: Routes = [
  { path: '', component: Home, title: 'Home' },
  {
    path: 'projects',
    loadComponent: () => import('./features/projects/projects').then((m) => m.Projects),
    title: 'Projects',
  },
  /**
   * The fallback for any facility without a page of its own.
   *
   * **A real project's own route goes ABOVE this line, never below.** Angular
   * matches in sequence and the first match wins, so a project domain mounted
   * at `projects/<its-slug>` with `loadChildren` overtakes this entry for that
   * one slug and leaves every other facility landing here. Put below it and
   * the project would never be reached — this pattern matches every slug.
   *
   * That ordering is the whole mechanism: nothing anywhere records which
   * facilities have pages, so there is no list to keep in step with the
   * routes.
   */
  {
    path: 'projects/:slug',
    loadComponent: () =>
      import('./features/under-reconstruction/under-reconstruction').then(
        (m) => m.UnderReconstruction,
      ),
    title: 'Under reconstruction',
  },
  {
    path: 'hobbies',
    loadComponent: () => import('./features/hobbies/hobbies').then((m) => m.Hobbies),
    title: 'Hobbies',
  },
  {
    path: 'contacts',
    loadComponent: () => import('./features/contacts/contacts').then((m) => m.Contacts),
    title: 'Contacts',
  },
];
