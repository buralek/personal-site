import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { HOBBIES_PATH, HobbiesApiService } from './hobbies-api.service';
import { HobbiesResponseDto, HobbyDto } from './model/hobby.dto';

/**
 * One hobby's worth of wire filler, so each case states only what it varies.
 *
 * Typed as the DTO, not the validated model: a spec standing in for the backend
 * has to be able to express a payload the backend should never send.
 */
function dto(overrides: Partial<HobbyDto> = {}): HobbyDto {
  return {
    id: 'reading',
    sort_order: 1,
    name: 'KITE FLYING',
    full_name: 'THE STRING',
    myth: 'The Kite — tethered, and pulling anyway.',
    right_ascension: '01h 02m',
    magnitude: 4.2,
    ...overrides,
  };
}

describe('HobbiesApiService', () => {
  let service: HobbiesApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /** Values nothing else in the app knows, so what comes out came from the wire. */
  const PAYLOAD: HobbiesResponseDto = {
    hobbies: [dto({ id: 'reading', sort_order: 1 }), dto({ id: 'plants', sort_order: 2 })],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(HobbiesApiService);
    httpMock = TestBed.inject(HttpTestingController);
    appRef = TestBed.inject(ApplicationRef);

    // The resource fetches from an effect, so nothing is in flight until the
    // effects are flushed.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('requests the hobbies resource at its absolute URL', () => {
    const request = httpMock.expectOne(testApiUrl(HOBBIES_PATH));

    expect(request.request.method).toBe('GET');
  });

  it('exposes an empty list before the response lands', () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH));

    expect(service.hobbies()).toEqual([]);
  });

  it('unwraps the envelope so consumers see a plain array', async () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.hobbies()).toEqual(PAYLOAD.hobbies);
  });

  it('drops a hobby naming a sky the catalog cannot draw, keeping the rest', async () => {
    // Dropping the row, not the response: one unknown sky costs that one
    // chart, never the whole atlas.
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush({
      hobbies: [dto({ id: 'no-such-sky' }), ...PAYLOAD.hobbies],
    } satisfies HobbiesResponseDto);
    await appRef.whenStable();

    expect(service.hobbies()).toEqual(PAYLOAD.hobbies);
    expect(service.resource.error()).toBeUndefined();
  });

  it('reports the failure and keeps the list empty when the endpoint is down', async () => {
    httpMock
      .expectOne(testApiUrl(HOBBIES_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await appRef.whenStable();

    expect(service.resource.error()).toBeDefined();
    expect(service.hobbies()).toEqual([]);
  });
});
