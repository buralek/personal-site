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

  /** {@link PAYLOAD}'s hobbies as parsed: the same rows, numbered by position. */
  const PARSED = [
    { ...PAYLOAD.hobbies[0], number: '01' },
    { ...PAYLOAD.hobbies[1], number: '02' },
  ];

  it('unwraps the envelope so consumers see a plain array', async () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.hobbies()).toEqual(PARSED);
  });

  it('numbers the hobbies by their served position, not by sort_order', async () => {
    // sort_order values with a gap: the numbers must still run 01, 02, 03.
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush({
      hobbies: [
        dto({ id: 'reading', sort_order: 10 }),
        dto({ id: 'plants', sort_order: 20 }),
        dto({ id: 'cycling', sort_order: 30 }),
      ],
    } satisfies HobbiesResponseDto);
    await appRef.whenStable();

    expect(service.hobbies().map((hobby) => hobby.number)).toEqual(['01', '02', '03']);
  });

  it('gives two hobbies with the same sort_order distinct numbers', async () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush({
      hobbies: [dto({ id: 'reading', sort_order: 5 }), dto({ id: 'plants', sort_order: 5 })],
    } satisfies HobbiesResponseDto);
    await appRef.whenStable();

    expect(service.hobbies().map((hobby) => hobby.number)).toEqual(['01', '02']);
  });

  it('pads the number to two digits and lets a hundredth hobby print three', async () => {
    const hundred = Array.from({ length: 100 }, (_, index) => dto({ sort_order: index }));
    httpMock
      .expectOne(testApiUrl(HOBBIES_PATH))
      .flush({ hobbies: hundred } satisfies HobbiesResponseDto);
    await appRef.whenStable();

    const numbers = service.hobbies().map((hobby) => hobby.number);
    expect(numbers[0]).toBe('01');
    expect(numbers[9]).toBe('10');
    expect(numbers[99]).toBe('100');
  });

  it('keeps a hobby whose sky the catalog cannot draw', async () => {
    // The page draws that hobby over an empty sky, so it keeps its place and
    // its number.
    const unknown = dto({ id: 'no-such-sky' });
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush({
      hobbies: [unknown, ...PAYLOAD.hobbies],
    } satisfies HobbiesResponseDto);
    await appRef.whenStable();

    expect(service.hobbies()).toEqual([
      { ...unknown, number: '01' },
      { ...PAYLOAD.hobbies[0], number: '02' },
      { ...PAYLOAD.hobbies[1], number: '03' },
    ]);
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
