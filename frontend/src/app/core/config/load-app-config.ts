import { AppConfig } from './app-config';

const CONFIG_PATH = '/config.json';

/**
 * Fetches and checks the runtime config, before anything is bootstrapped.
 *
 * Rejects rather than falling back to a default host: a wrong host would
 * render every endpoint's failure state against an API that may be fine,
 * where a rejection leaves no app and the reason in the console.
 *
 * `no-store` because the file changes per deployment while its URL never
 * does, so a cached copy could point a fresh build at the previous host.
 */
export async function loadAppConfig(): Promise<AppConfig> {
  const response = await fetch(CONFIG_PATH, { cache: 'no-store' });

  if (!response.ok) {
    throw new Error(`Failed to load ${CONFIG_PATH}: HTTP ${response.status}`);
  }

  let raw: unknown;
  try {
    raw = await response.json();
  } catch (cause) {
    throw new Error(`Failed to parse ${CONFIG_PATH}: not valid JSON`, { cause });
  }

  const apiBaseUrl = (raw as Partial<AppConfig> | null)?.apiBaseUrl;

  if (typeof apiBaseUrl !== 'string' || apiBaseUrl === '') {
    throw new Error(`Invalid ${CONFIG_PATH}: apiBaseUrl is missing or empty`);
  }
  // Paths start with `/`, so a trailing one here would double it.
  if (apiBaseUrl.endsWith('/')) {
    throw new Error(`Invalid ${CONFIG_PATH}: apiBaseUrl must not end with '/'`);
  }

  return { apiBaseUrl };
}
