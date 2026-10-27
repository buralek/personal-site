import { InjectionToken, inject } from '@angular/core';

/** What the FE learns about its environment at startup, from `config.json`. */
export interface AppConfig {
  /** The API origin, with no trailing slash — paths start with one. */
  readonly apiBaseUrl: string;
}

/**
 * The single place the API host comes from.
 *
 * The API gets its own origin because the FE owns client-side routes named
 * after the same things the API serves — `/projects`, `/hobbies` — and one
 * origin cannot answer a single path with both `index.html` and JSON. Every
 * resource URL in every domain is built from this value, so the host is agreed
 * once and never retyped.
 *
 * App tier rather than the station domain: every domain calls the same host.
 *
 * Fetched from `/config.json` before bootstrap rather than baked into the
 * build, so one built image serves every environment — the host is a fact
 * about where the FE is deployed, not about what was compiled. Provided as a
 * plain value once loaded, so nothing downstream ever waits on it.
 *
 * Development reaches the local backend by the same absolute URL, from
 * `public/config.json` — a dev proxy is impossible here, since forwarding
 * `/contacts` from `ng serve` would recreate the very route collision the
 * separate host exists to prevent. The backend allows the `ng serve` origin
 * via CORS instead.
 */
export const APP_CONFIG = new InjectionToken<AppConfig>('APP_CONFIG');

/**
 * The absolute URL of an API path. Call from an injection context — a field
 * initializer or a functional interceptor.
 *
 * The one place host and path are joined, so a client and its mock responder
 * cannot join them differently and silently stop matching.
 */
export function injectApiUrl(path: string): string {
  return `${inject(APP_CONFIG).apiBaseUrl}${path}`;
}
