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
