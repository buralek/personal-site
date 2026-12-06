import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { CONTACTS_PATH, ContactsApiService } from './contacts-api.service';
import { ContactsResponse } from './model/contact.model';

describe('ContactsApiService', () => {
  let service: ContactsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /**
   * A payload with values nothing else in the app knows about: whatever comes
   * back out of the service can then only have come from the wire.
   *
   * One channel is `OFF` and not high-priority on purpose. Each consumer
   * subsets this list for itself — the console draws all of it, the home
   * card only its high-priority live entries — so the envelope test below
   * doubles as the guard that the service itself filters nothing.
   */
  const PAYLOAD: ContactsResponse = {
    contacts: [
      {
        id: 'github',
        sort_order: 1,
        channel: 'GITHUB',
        label: 'github.com/someone',
        href: 'https://github.com/someone',
        hint: 'for code',
        state: 'LIVE',
        high_priority: true,
      },
      {
        id: 'post',
        sort_order: 2,
        channel: 'POST',
        label: 'somewhere',
        href: '',
        hint: 'the slow lane',
        state: 'OFF',
        high_priority: false,
      },
    ],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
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
    const request = httpMock.expectOne(testApiUrl(CONTACTS_PATH));

    expect(request.request.method).toBe('GET');
  });

  it('exposes an empty list before the response lands', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));

    expect(service.contacts()).toEqual([]);
  });

  it('unwraps the envelope so consumers see a plain array', async () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.contacts()).toEqual(PAYLOAD.contacts);
  });

  it('reports the failure and keeps the list empty when the endpoint is down', async () => {
    httpMock
      .expectOne(testApiUrl(CONTACTS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await appRef.whenStable();

    expect(service.resource.error()).toBeDefined();
    expect(service.contacts()).toEqual([]);
  });
});
