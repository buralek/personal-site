import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { of } from 'rxjs';

import { injectApiUrl } from '@app/core/config/app-config';
import { HOBBIES_PATH } from '../hobbies-api.service';
import { MOCK_HOBBIES } from './mock-hobbies';

/**
 * Answers `GET /hobbies` with {@link MOCK_HOBBIES} so the star atlas has charts
 * to draw during frontend-only development, and passes everything else
 * through. Scaffolding with an end date: when the backend serves this route,
 * this `mock/` folder and its line in `station.providers.ts` are deleted.
 *
 * Scoped to this one URL, so it can be toggled off on its own — comment it out
 * of `station.providers.ts` and reload to check that the page still draws its
 * head, strip and atlas band with nothing charted.
 */
export const mockHobbiesInterceptor: HttpInterceptorFn = (req, next) =>
  req.method === 'GET' && req.url === injectApiUrl(HOBBIES_PATH)
    ? of(new HttpResponse({ status: 200, body: MOCK_HOBBIES }))
    : next(req);
