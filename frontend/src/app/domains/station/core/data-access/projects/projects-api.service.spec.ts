import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { ProjectDto, ProjectsResponseDto } from './model/project.dto';
import { Project } from './model/project.model';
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
    sort_order: 1,
    building_id: 'signal-relay-tower',
    facility_type: 'TIDE GAUGE · TYPE-Q',
    short_label: 'TIDE GAUGE',
    name: 'Tide Gauge Array',
    state: 'LIVE',
    site_url: null,
    summary: 'Reading the water.',
    year_from: 2014,
    year_to: 2016,
    company: 'Netcracker',
    company_url: 'https://www.netcracker.com/',
    position: 'Senior Java Engineer',
    stack: ['RUST'],
    ...overrides,
  };
}

/**
 * What the service hands out for a served list: each dossier plus the number
 * its position earns. Only for payloads the catalog can draw in full.
 */
function numbered(dtos: ProjectDto[]): Project[] {
  return dtos.map((project, index) => ({
    ...(project as Project),
    number: String(index + 1).padStart(2, '0'),
  }));
}

describe('ProjectsApiService', () => {
  let service: ProjectsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /**
   * A payload with values nothing else in the app knows about: whatever comes
   * back out of the service can then only have come from the wire.
   *
   * One facility is finished, with a closed year range, and one is still running
   * with `year_to: null`, so the envelope test doubles as the guard that the
   * service passes both through untouched rather than normalising either.
   */
  const PAYLOAD: ProjectsResponseDto = {
    projects: [
      dto({ url: 'tide-gauge', building_id: 'signal-relay-tower' }),
      dto({
        url: 'kiln',
        building_id: 'warehouse',
        state: 'ON_RECONSTRUCTION',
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
    vi.restoreAllMocks();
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

    expect(service.projects()).toEqual(numbered(PAYLOAD.projects));
  });

  it('numbers the facilities by their served position', async () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [
        dto({ url: 'first', sort_order: 10 }),
        dto({ url: 'second', sort_order: 20 }),
        dto({ url: 'third', sort_order: 30 }),
      ],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    // The position decides, not the sort_order value: 10, 20 and 30 would
    // otherwise print as gaps.
    expect(service.projects().map((project) => project.number)).toEqual(['01', '02', '03']);
  });

  it('gives two facilities with the same sort_order distinct numbers', async () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [dto({ url: 'alpha', sort_order: 1 }), dto({ url: 'beta', sort_order: 1 })],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects().map((project) => project.number)).toEqual(['01', '02']);
  });

  it('pads the number to two digits and no further', async () => {
    const hundred = Array.from({ length: 100 }, (_, index) => dto({ url: `facility-${index}` }));
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: hundred,
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    const numbers = service.projects().map((project) => project.number);
    expect(numbers[0]).toBe('01');
    expect(numbers[9]).toBe('10');
    expect(numbers[99]).toBe('100');
  });

  it('drops a facility naming a building the catalog cannot draw', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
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
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    // Dropping the row, not the response: one unknown building costs that one
    // facility, never the whole colony.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [dto({ building_id: 'no-such-building' }), ...PAYLOAD.projects],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects()).toEqual(numbered(PAYLOAD.projects));
    expect(service.resource.error()).toBeUndefined();
  });

  it('numbers the kept facilities without a gap where one was dropped', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [
        dto({ url: 'first' }),
        dto({ url: 'ghost', building_id: 'no-such-building' }),
        dto({ url: 'third' }),
      ],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(service.projects().map((project) => [project.url, project.number])).toEqual([
      ['first', '01'],
      ['third', '02'],
    ]);
  });

  it('warns once per dropped facility, naming its url and building', async () => {
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({
      projects: [
        dto({ url: 'tide-gauge' }),
        dto({ url: 'ghost', building_id: 'no-such-building' }),
      ],
    } satisfies ProjectsResponseDto);
    await appRef.whenStable();

    expect(warn).toHaveBeenCalledTimes(1);
    expect(warn.mock.calls[0][0]).toContain('ghost');
    expect(warn.mock.calls[0][0]).toContain('no-such-building');
  });

  it('warns about nothing when every building is known', async () => {
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(warn).not.toHaveBeenCalled();
  });

  it('exposes an empty list when every facility is undrawable', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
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
