import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { of } from 'rxjs';

import { CONTACTS_URL } from './contacts.service';
import { MOCK_CONTACTS } from './mock-contacts';

/**
 * Answers `GET /api/contacts` with {@link MOCK_CONTACTS} so the contact card
 * renders during frontend-only development, and passes everything else
 * through. The mock lives at the transport layer precisely so the code above
 * it is already the real thing: when the backend serves this route, the whole
 * frontend change is dropping this interceptor from `app.config.ts`.
 *
 * Scoped to this one URL on purpose. If it also answered `/api/station`, the
 * control panel's disconnected state would become unreachable in development —
 * and that state has to stay verifiable, since the backend genuinely isn't
 * running yet.
 */
export const mockContactsInterceptor: HttpInterceptorFn = (req, next) =>
  req.method === 'GET' && req.url === CONTACTS_URL
    ? of(new HttpResponse({ status: 200, body: MOCK_CONTACTS }))
    : next(req);
