import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';

import { routes } from './app.routes';
import { stationInterceptors } from '@station/station.providers';

/**
 * Composition root for providers. It names each domain and spreads what that
 * domain declares, so a domain's internals are never reached into from here.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    /* `withComponentInputBinding` so a routed component reads its own URL
       through an `input()` like any other value, instead of injecting
       `ActivatedRoute` and unwrapping an observable for one string. The
       router's params, data and query params bind to inputs whose names
       match; a component declaring none is unaffected. */
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(withInterceptors([...stationInterceptors])),
  ],
};
