import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { ProjectDto, ProjectsResponseDto } from './model/project.dto';
import { PROJECTS_PATH, ProjectsApiService } from './projects-api.service';

/**
 * One dossier's worth of wire filler, so each case states only what it varies.
 *
 * Typed as the DTO, not the validated model: a spec standing in for the backend
 * has to be able to express a payload the backend should never send.
 */
function dto(overrides: Partial<ProjectDto> = {}): ProjectDto {
  return {
    url: 'tide-gauge',
    number: '11',
    building_id: 'signal-relay-tower',
    facility_type: 'TIDE GAUGE · TYPE-Q',
    short_label: 'TIDE GAUGE',
    name: 'Tide Gauge Array',
    state: 'LIVE',
    summary: 'Reading the water.',
    year_from: 2014,
    year_to: 2016,
    company: 'Netcracker',
    position: 'Senior Java Engineer',
    stack: ['RUST'],
    ...overrides,
  };
}

describe('ProjectsApiService', () => {
  let service: ProjectsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /**
   * A payload with values nothing else in the app knows about: whatever comes
   * back out of the service can then only have come from the wire.
   *
   * One facility is archived with a closed year range and one is still running
   * with `year_to: null`, so the envelope test doubles as the guard that the
   * service passes both through untouched rather than normalising either.
   */
  const PAYLOAD: ProjectsResponseDto = {
    projects: [
      dto({ url: 'tide-gauge', building_id: 'signal-relay-tower' }),
      dto({
        url: 'kiln',
        building_id: 'warehouse',
        state: 'EXPERIMENT',
        year_from: 2027,
        year_to: null,
      }),
    ],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ProjectsApiService);
    httpMock = TestBed.inject(HttpTestingController);
    appRef = TestBed.inject(ApplicationRef);

    // The resource fetches from an effect, so nothing is in flight until the
    // effects are flushed.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('requests the projects resource at its absolute URL', () => {
    // The constant, never a retyped literal — the assertion follows the host.
    const request = httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(request.request.method).toBe('GET');
  });

  it('exposes an empty list before the response lands', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(service.projects()).toEqual([]);
  });

  it('unwraps the envelope so consumers see a plain array', async () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.projects()).toEqual(PAYLOAD.projects);
  });

  it('drops a facility naming a building the catalog cannot draw', async () => {
    // The reason the wire type and the app's type are not the same type. A
    // response is an unchecked cast, so this row satisfies `ProjectDto`
    // perfectly and would have drawn nothing at all downstream.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [
        dto({ url: 'tide-gauge', building_id: 'signal-relay-tower' }),
        dto({ url: 'ghost', building_id: 'no-such-building' }),
      ],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects().map((project) => project.url)).toEqual(['tide-gauge']);
  });

  it('keeps the rest of the payload when one facility is dropped', async () => {
    // Dropping the row, not the response: one unknown building costs that one
    // facility, never the whole colony.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [dto({ building_id: 'no-such-building' }), ...PAYLOAD.projects],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects()).toEqual(PAYLOAD.projects);
    expect(service.resource.error()).toBeUndefined();
  });

  it('exposes an empty list when every facility is undrawable', async () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [dto({ building_id: 'no-such-building' })],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects()).toEqual([]);
  });

  it('reports the failure and keeps the list empty when the endpoint is down', async () => {
    httpMock
      .expectOne(testApiUrl(PROJECTS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await appRef.whenStable();

    expect(service.resource.error()).toBeDefined();
    expect(service.projects()).toEqual([]);
  });
});
