import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { CONTACTS_URL, ContactsApiService } from './contacts-api.service';
import { ContactsResponse } from './model/contact.model';

describe('ContactsApiService', () => {
  let service: ContactsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /**
   * A payload with values nothing else in the app knows about: whatever comes
   * back out of the service can then only have come from the wire.
   */
  const PAYLOAD: ContactsResponse = {
    items: [
      {
        id: 'github',
        channel: 'GITHUB',
        label: 'github.com/someone',
        href: 'https://github.com/someone',
      },
    ],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ContactsApiService);
    httpMock = TestBed.inject(HttpTestingController);
    appRef = TestBed.inject(ApplicationRef);

    // The resource fetches from an effect, so nothing is in flight until the
    // effects are flushed.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('requests the contacts resource at its absolute URL', () => {
    // The constant, never a retyped literal — the assertion follows the host.
    const request = httpMock.expectOne(CONTACTS_URL);

    expect(request.request.method).toBe('GET');
  });

  it('exposes an empty list before the response lands', () => {
    httpMock.expectOne(CONTACTS_URL);

    expect(service.contacts()).toEqual([]);
  });

  it('unwraps the items envelope so consumers see a plain array', async () => {
    httpMock.expectOne(CONTACTS_URL).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.contacts()).toEqual(PAYLOAD.items);
  });

  it('reports the failure and keeps the list empty when the endpoint is down', async () => {
    httpMock
      .expectOne(CONTACTS_URL)
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await appRef.whenStable();

    expect(service.resource.error()).toBeDefined();
    expect(service.contacts()).toEqual([]);
  });
});
