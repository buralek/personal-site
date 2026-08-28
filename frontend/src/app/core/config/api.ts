import { isDevMode } from '@angular/core';

/**
 * The single place the API host is spelled.
 *
 * The API gets its own origin because the SPA owns client-side routes named
 * after the same things the API serves — `/projects`, `/hobbies` — and one
 * origin cannot answer a single path with both `index.html` and JSON. Every
 * resource URL in every domain is built from this constant, so the host is
 * agreed once and never retyped.
 *
 * App tier rather than the station domain: every domain calls the same host.
 *
 * A build-time constant on purpose, not a runtime-fetched config. That is what
 * lets each resource's URL stay a plain exported string, so mock interceptors
 * and specs keep importing one constant instead of calling a factory.
 *
 * Development uses the local backend and reaches it by the same absolute URL —
 * a dev proxy is impossible here, since forwarding `/contacts` from `ng serve`
 * would recreate the very route collision the separate host exists to prevent.
 * The backend allows the `ng serve` origin via CORS instead.
 */
export const API_BASE = isDevMode() ? 'http://localhost:8080' : 'https://api.buralek.site';
