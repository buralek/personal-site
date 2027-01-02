import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import {
  ProjectDto,
  ProjectsResponseDto,
} from '@station/core/data-access/projects/model/project.dto';
import { PROJECTS_PATH } from '@station/core/data-access/projects/projects-api.service';
import { UnderReconstruction } from './under-reconstruction';

/** One served facility, so each case states only what it varies. */
function dto(overrides: Partial<ProjectDto> = {}): ProjectDto {
  return {
    url: 'personal-site',
    sort_order: 1,
    building_id: 'main-glass-dome',
    facility_type: 'GEODESIC GLASS DOME · TYPE-H',
    short_label: 'PERSONAL SITE STATION',
    name: 'Haarlem Station · Personal Site',
    state: 'SHIPPING',
    site_url: null,
    summary: 'A hand-built portfolio.',
    year_from: 2026,
    year_to: null,
    company: 'Personal',
    company_url: null,
    position: 'Senior Software Engineer',
    stack: ['CSS'],
    ...overrides,
  };
}

describe('UnderReconstruction', () => {
  let harness: RouterTestingHarness;
  let httpMock: HttpTestingController;
  let el: HTMLElement;

  /**
   * Navigates to a facility's URL, the way a reader arrives: through the
   * router, so the `slug` input is bound by the real mechanism rather than
   * set by hand.
   */
  async function visit(slug: string): Promise<void> {
    await harness.navigateByUrl(`/projects/${slug}`, UnderReconstruction);
    el = harness.routeNativeElement as HTMLElement;
  }

  /** Answers the page's one request, then waits for the render it triggers. */
  async function respondWith(projects: ProjectDto[]): Promise<void> {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({ projects } satisfies ProjectsResponseDto);
    await harness.fixture.whenStable();
  }

  function text(selector: string): string {
    return (el.querySelector(selector)?.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(
          [{ path: 'projects/:slug', component: UnderReconstruction }],
          withComponentInputBinding(),
        ),
        provideTestAppConfig(),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    httpMock = TestBed.inject(HttpTestingController);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('names the facility the reader tried to enter', async () => {
    // Served second, so its number is "02": the number comes from the
    // position, not the wire.
    await visit('personal-site');
    await respondWith([
      dto({ url: 'order-entry', building_id: 'order-entry-needle', sort_order: 1 }),
      dto({ sort_order: 2 }),
    ]);

    expect(text('.kicker')).toContain('FACILITY 02 · GEODESIC GLASS DOME · TYPE-H');
    expect(text('.lede')).toContain('Haarlem Station · Personal Site is being rebuilt');
    expect(text('.notice')).toContain('PERSONAL SITE STATION');
  });

  it('says the same thing in general terms for a slug it does not serve', async () => {
    await visit('nonsense');
    await respondWith([dto()]);

    expect(text('.kicker')).toContain('THE FACILITIES · MARS SURFACE');
    expect(text('.lede')).toContain('This facility is being rebuilt');
    expect(text('.notice')).toContain('THIS FACILITY');
  });

  it('never says "not found"', async () => {
    // A slug matching nothing is far more likely to be a renamed facility than
    // an invented URL, and the useful thing on the page is the way back.
    await visit('nonsense');
    await respondWith([dto()]);

    expect(el.textContent?.toLowerCase()).not.toContain('not found');
    expect(el.textContent).not.toContain('404');
  });

  it('shows the generic rendering while the request is in flight', async () => {
    // No flush. The resource's default is an empty list, so a matched facility
    // is indistinguishable from an unmatched one until the answer lands — and
    // the page must not print a heading it is about to take back.
    await visit('personal-site');
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(text('.kicker')).toContain('THE FACILITIES · MARS SURFACE');
    expect(text('.notice')).toContain('THIS FACILITY');
  });

  it('fills in the facility once the answer lands', async () => {
    // The other half of the loading case: the page says less, then more, and
    // never contradicts itself.
    await visit('personal-site');
    expect(text('.kicker')).toContain('THE FACILITIES · MARS SURFACE');

    await respondWith([dto()]);

    expect(text('.kicker')).toContain('FACILITY 01');
  });

  it('wears the same heading whichever rendering it is', async () => {
    await visit('nonsense');
    await respondWith([dto()]);

    // The page's identity does not depend on whether it could name a facility.
    expect(text('h1')).toContain('UNDER RECONSTRUCTION');
  });

  it('offers a real link back to the surface map', async () => {
    await visit('personal-site');
    await respondWith([dto()]);
    const back = el.querySelector<HTMLAnchorElement>('.back');

    // An anchor with a real href, not a button calling history.back(): a reader
    // who arrived from a shared URL has nothing behind them, and middle-click
    // and open-in-new-tab have to work.
    expect(back?.tagName.toLowerCase()).toBe('a');
    expect(back?.getAttribute('href')).toBe('/projects');
  });

  it('stands the notice on the shared console plate', async () => {
    await visit('personal-site');
    await respondWith([dto()]);

    // The chassis the other pages wear, so this reads as the same station
    // rather than as a browser error.
    expect(el.querySelector('.panel-wrap .frame')).toBeTruthy();
    expect(text('.panel-head .title')).toBe('RECONSTRUCTION NOTICE');
  });
});
