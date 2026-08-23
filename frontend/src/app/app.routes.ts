import { Routes } from '@angular/router';

import { stationRoutes } from '@station/station.routes';

/**
 * Composition root for routing: it mounts domains and owns nothing itself.
 *
 * Each project domain is added here as `projects/<slug>` with a real
 * `loadChildren`, so it lands in its own chunk. The `projects` index page
 * itself belongs to the station — it lists every project, so no single
 * project's backend could serve it.
 */
export const routes: Routes = [...stationRoutes];
