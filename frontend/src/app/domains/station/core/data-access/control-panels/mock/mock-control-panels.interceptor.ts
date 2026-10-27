import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { of } from 'rxjs';

import { injectApiUrl } from '@app/core/config/app-config';
import { CONTROL_PANELS_PATH } from '../control-panels-api.service';
import { MOCK_CONTROL_PANELS } from './mock-control-panels';

/**
 * Answers `GET /control-panels` with {@link MOCK_CONTROL_PANELS} so the panel's
 * instruments render during frontend-only development, and passes everything
 * else through. The mock lives at the transport layer precisely so the code
 * above it is already the real thing: when the backend serves this route, the
 * whole frontend change is deleting this `mock/` folder and its line in
 * `station.providers.ts`. That is what the folder is for — this is scaffolding
 * with an end date, not a fixture. Kept past its endpoint it becomes a second
 * source of truth for the response shape, and the two drift silently, since
 * only one of them is ever exercised in production.
 *
 * Scoped to this one URL on purpose: one interceptor per resource, each
 * importing its own path constant. That is what makes the endpoints fail
 * independently, and what lets either one be toggled off on its own — comment
 * this interceptor out of `station.providers.ts` and reload to check the
 * panel's SIGNAL LOST rendering without touching the contact card.
 */
export const mockControlPanelsInterceptor: HttpInterceptorFn = (req, next) =>
  req.method === 'GET' && req.url === injectApiUrl(CONTROL_PANELS_PATH)
    ? of(new HttpResponse({ status: 200, body: MOCK_CONTROL_PANELS }))
    : next(req);
