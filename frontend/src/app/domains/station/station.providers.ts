import { HttpInterceptorFn } from '@angular/common/http';

import { mockContactsInterceptor } from './core/data-access/contacts/mock/mock-contacts.interceptor';
import { mockControlPanelsInterceptor } from './core/data-access/control-panels/mock/mock-control-panels.interceptor';
import { mockHobbiesInterceptor } from './core/data-access/hobbies/mock/mock-hobbies.interceptor';
import { mockProjectsInterceptor } from './core/data-access/projects/mock/mock-projects.interceptor';
import { mockTransmissionsInterceptor } from './core/data-access/transmissions/mock/mock-transmissions.interceptor';

/**
 * What the station domain contributes to the app's HTTP pipeline.
 *
 * An interceptor list rather than a `Provider[]`, because interceptors are
 * composed into `provideHttpClient(withInterceptors(...))` at the root and
 * cannot be added from anywhere else. The point of the export is the same
 * either way: `app.config.ts` names the domain, never a file inside it, so
 * adding a domain touches one line instead of growing an import list.
 *
 * Registered unconditionally, not behind `isDevMode()`. What decides whether a
 * mock answers is whether the backend serves that route yet, and that is not
 * the same question as which build is running: the site is deployed ahead of
 * its API, so a production build gated off would render SIGNAL LOST where a
 * reader should see a station. Each entry is deleted with its `mock/` folder in
 * the same change that points the app at the real route — that deletion is the
 * whole frontend cost of the endpoint going live.
 *
 * Nothing else is faked. A route with no mock here must keep failing, so its
 * error state stays honest.
 */
export const stationInterceptors: HttpInterceptorFn[] = [
  mockContactsInterceptor,
  mockControlPanelsInterceptor,
  mockHobbiesInterceptor,
  mockProjectsInterceptor,
  mockTransmissionsInterceptor,
];
