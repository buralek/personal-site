import { HttpInterceptorFn } from '@angular/common/http';
import { isDevMode } from '@angular/core';

import { mockContactsInterceptor } from './core/data-access/contacts/mock/mock-contacts.interceptor';

/**
 * What the station domain contributes to the app's HTTP pipeline.
 *
 * An interceptor list rather than a `Provider[]`, because interceptors are
 * composed into `provideHttpClient(withInterceptors(...))` at the root and
 * cannot be added from anywhere else. The point of the export is the same
 * either way: `app.config.ts` names the domain, never a file inside it, so
 * adding a domain touches one line instead of growing an import list.
 *
 * Development-only. A production build registers nothing here, so the same
 * `HttpClient` calls the real contacts' endpoint. Nothing else is faked —
 * requests to routes the backend doesn't serve yet must keep failing, so their
 * error states stay honest.
 */
export const stationInterceptors: HttpInterceptorFn[] = isDevMode()
  ? [mockContactsInterceptor]
  : [];
