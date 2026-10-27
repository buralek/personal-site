import { loadAppConfig } from './load-app-config';

describe('loadAppConfig', () => {
  function serve(body: string, status = 200): void {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(body, { status }));
  }

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('resolves with the API base URL from a valid file', async () => {
    serve(JSON.stringify({ apiBaseUrl: 'https://api.example.test' }));

    await expect(loadAppConfig()).resolves.toEqual({ apiBaseUrl: 'https://api.example.test' });
  });

  it('fetches /config.json past the HTTP cache', async () => {
    serve(JSON.stringify({ apiBaseUrl: 'https://api.example.test' }));

    await loadAppConfig();

    expect(globalThis.fetch).toHaveBeenCalledWith('/config.json', { cache: 'no-store' });
  });

  it('rejects naming config.json when the file is missing', async () => {
    serve('not found', 404);

    await expect(loadAppConfig()).rejects.toThrow(/config\.json.*404/);
  });

  it('rejects naming config.json when the file is not JSON', async () => {
    serve('{ apiBaseUrl: ');

    await expect(loadAppConfig()).rejects.toThrow(/config\.json.*not valid JSON/);
  });

  it('rejects naming config.json when apiBaseUrl is empty', async () => {
    serve(JSON.stringify({ apiBaseUrl: '' }));

    await expect(loadAppConfig()).rejects.toThrow(/config\.json.*missing or empty/);
  });

  it('rejects naming config.json when apiBaseUrl is missing', async () => {
    serve(JSON.stringify({}));

    await expect(loadAppConfig()).rejects.toThrow(/config\.json.*missing or empty/);
  });

  it('rejects naming config.json when apiBaseUrl ends in a slash', async () => {
    serve(JSON.stringify({ apiBaseUrl: 'https://api.example.test/' }));

    await expect(loadAppConfig()).rejects.toThrow(/config\.json.*must not end with '\/'/);
  });
});
