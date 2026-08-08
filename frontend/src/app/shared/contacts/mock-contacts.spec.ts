import { HttpHandlerFn, HttpRequest, HttpResponse } from '@angular/common/http';
import { firstValueFrom, of } from 'rxjs';

import { CONTACTS_URL } from './contacts.service';
import { MOCK_CONTACTS } from './mock-contacts';
import { mockContactsInterceptor } from './mock-contacts.interceptor';

describe('MOCK_CONTACTS', () => {
  it('serves a complete contact for every channel', () => {
    expect(MOCK_CONTACTS.length).toBeGreaterThan(0);
    for (const contact of MOCK_CONTACTS) {
      expect(contact.id.length).toBeGreaterThan(0);
      expect(contact.channel.length).toBeGreaterThan(0);
      expect(contact.label.length).toBeGreaterThan(0);
      // Off-site URLs only: the card opens every link in a new tab
      // unconditionally, so a scheme that must open in place (a `mailto:`)
      // has to fail here until that rule is made conditional again.
      expect(contact.href).toMatch(/^https:\/\//);
    }
  });

  it('keys every contact uniquely', () => {
    const ids = MOCK_CONTACTS.map((contact) => contact.id);
    expect(new Set(ids).size).toBe(ids.length);
  });

  it('carries no real contact details', () => {
    // The whole point of fetching contacts is that one system knows the real
    // addresses, and this public repo is not it. Guards against them being
    // pasted back in the next time someone wants the card to look finished.
    const payload = JSON.stringify(MOCK_CONTACTS).toLowerCase();
    for (const real of ['buralek', 'aleksandr-burashnikov']) {
      expect(payload).not.toContain(real);
    }
  });
});

describe('mockContactsInterceptor', () => {
  const refuse: HttpHandlerFn = () => {
    throw new Error('the mocked request should never reach the network');
  };

  it('answers the contacts endpoint without forwarding it', async () => {
    const event = await firstValueFrom(
      mockContactsInterceptor(new HttpRequest('GET', CONTACTS_URL), refuse),
    );

    expect(event).toBeInstanceOf(HttpResponse);
    expect((event as HttpResponse<unknown>).body).toEqual(MOCK_CONTACTS);
  });

  it('forwards every other request untouched', async () => {
    // Scoping matters: faking /api/station too would make the control panel's
    // disconnected state unreachable in development, and that state has to
    // stay verifiable while the backend isn't running.
    const request = new HttpRequest('GET', '/api/station');
    let forwarded: HttpRequest<unknown> | undefined;
    const next: HttpHandlerFn = (req) => {
      forwarded = req;
      return of(new HttpResponse({ status: 204 }));
    };

    const event = await firstValueFrom(mockContactsInterceptor(request, next));

    expect(forwarded).toBe(request);
    expect((event as HttpResponse<unknown>).status).toBe(204);
  });

  it('forwards writes to the contacts endpoint', async () => {
    const request = new HttpRequest('POST', CONTACTS_URL, {});
    let forwarded = false;
    const next: HttpHandlerFn = () => {
      forwarded = true;
      return of(new HttpResponse({ status: 204 }));
    };

    await firstValueFrom(mockContactsInterceptor(request, next));

    expect(forwarded).toBe(true);
  });
});
