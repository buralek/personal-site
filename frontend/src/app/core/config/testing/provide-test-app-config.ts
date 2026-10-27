import { Provider } from '@angular/core';

import { APP_CONFIG } from '../app-config';

/** A host no real environment uses, so a spec can't pass by reaching one. */
export const TEST_API_ORIGIN = 'http://api.test';

/** `APP_CONFIG` for specs, standing in for the `config.json` main.ts loads. */
export function provideTestAppConfig(): Provider {
  return { provide: APP_CONFIG, useValue: { apiBaseUrl: TEST_API_ORIGIN } };
}

/**
 * The spec-side twin of `injectApiUrl`: the URL a client built under
 * {@link provideTestAppConfig} requests, for `HttpTestingController` to match.
 */
export function testApiUrl(path: string): string {
  return `${TEST_API_ORIGIN}${path}`;
}
