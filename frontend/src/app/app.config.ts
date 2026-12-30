import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';

import { routes } from './app.routes';

/**
 * Composition root for providers: only what the whole app shares. The domains
 * reach it through `routes`, never through an import of a domain's internals.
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
    provideHttpClient(),
  ],
};
