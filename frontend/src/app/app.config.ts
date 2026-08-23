import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { stationInterceptors } from '@station/station.providers';

/**
 * Composition root for providers. It names each domain and spreads what that
 * domain declares, so a domain's internals are never reached into from here.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([...stationInterceptors])),
  ],
};
