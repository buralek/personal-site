import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, isDevMode, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { mockContactsInterceptor } from './core/data-access/contacts/mock/mock-contacts.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    // The contacts mock is a development-only responder: a production build
    // registers no interceptors, so the same HttpClient calls the real
    // `/api/contacts`. Nothing else is faked — requests to routes the backend
    // doesn't serve yet must keep failing, so their error states stay honest.
    provideHttpClient(withInterceptors(isDevMode() ? [mockContactsInterceptor] : [])),
  ],
};
