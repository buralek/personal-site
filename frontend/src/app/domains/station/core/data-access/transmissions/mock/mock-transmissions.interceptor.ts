import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { of } from 'rxjs';

import { injectApiUrl } from '@app/core/config/app-config';
import { TRANSMISSIONS_PATH } from '../transmissions-api.service';

/**
 * Accepts `POST /transmissions` with the `202` the backend will answer, so the
 * composer can be built and checked before the endpoint exists.
 *
 * Scoped to this one URL and importing the path constant from the service, so
 * the two cannot drift and no other request is touched.
 *
 * To exercise the composer's failed state, swap the accepted response for the
 * error below and reload — no other change, and nothing else on the page is
 * affected:
 *
 * ```ts
 * return throwError(() => new HttpErrorResponse({ status: 429, url: req.url }));
 * ```
 */
export const mockTransmissionsInterceptor: HttpInterceptorFn = (req, next) =>
  req.method === 'POST' && req.url === injectApiUrl(TRANSMISSIONS_PATH)
    ? of(new HttpResponse<void>({ status: 202 }))
    : next(req);
