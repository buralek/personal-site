import { BreakpointObserver, BreakpointState } from '@angular/cdk/layout';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { BehaviorSubject, map } from 'rxjs';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import {
  ProjectDto,
  ProjectsResponseDto,
} from '@station/core/data-access/projects/model/project.dto';
import { PROJECTS_PATH } from '@station/core/data-access/projects/projects-api.service';
import { PHONE_QUERY, Projects } from './projects';

/**
 * One dossier's worth of filler, so each case states only what it varies.
 *
 * Typed as the wire DTO — the one place outside the service that may be, since
 * a spec here stands in for the backend and has to be able to serve a payload
 * the backend should never send.
 */
function project(overrides: Partial<ProjectDto> = {}): ProjectDto {
  return {
    url: 'tide-gauge',
    sort_order: 1,
    building_id: 'signal-relay-tower',
    facility_type: 'TIDE GAUGE · TYPE-Q',
    short_label: 'TIDE GAUGE',
    name: 'Tide Gauge Array',
    state: 'LIVE',
    summary: 'Reading the water.',
    year_from: 2020,
    year_to: null,
    company: 'Personal',
    position: 'Senior Software Engineer',
    stack: ['RUST'],
    ...overrides,
  };
}

describe('Projects', () => {
  let component: Projects;
  let fixture: ComponentFixture<Projects>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /**
   * Three facilities, and the earliest year is deliberately not the first
   * entry: the span has to be the minimum across the list rather than whatever
   * the payload happened to put first.
   */
  const PAYLOAD: ProjectDto[] = [
    project({ url: 'kiln', building_id: 'warehouse', year_from: 2027 }),
    project({ url: 'tide-gauge', building_id: 'signal-relay-tower', year_from: 2019 }),
    project({ url: 'mast', building_id: 'order-entry-needle', year_from: 2024 }),
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Projects],
      // The dossier card's way-in is a routerLink, which needs a router.
      providers: [
        provideTestAppConfig(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Projects);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /**
   * Answers the page's one request, then waits for the render it triggers.
   * Flushes the wire payload — envelope and all — because here the spec stands
   * in for the backend; the page still only ever sees the unwrapped
   * `Project[]` the service hands it.
   */
  async function respondWith(projects: ProjectDto[]): Promise<void> {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({ projects } satisfies ProjectsResponseDto);
    await fixture.whenStable();
  }

  /** Collapses the whitespace a template adds, so copy can be compared whole. */
  function text(selector: string): string {
    return (el.querySelector(selector)?.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  function pads(): HTMLElement[] {
    return [...el.querySelectorAll<HTMLElement>('app-facility-pad')];
  }

  /**
   * Which structures are drawn as selected, by their position in the payload.
   *
   * By index rather than by name: these fixtures differ only in `url` and
   * building, and the tag copy they share is what a reader sees, so there is
   * nothing on the page that would tell two of them apart.
   */
  function activePads(): number[] {
    return pads().flatMap((pad, index) =>
      pad.querySelector('button')?.classList.contains('is-active') ? [index] : [],
    );
  }

  /** The figure under one caption, found by the caption rather than by index. */
  function stat(label: string): string {
    const pairs = [...el.querySelectorAll('.stats .stat')];
    const match = pairs.find((pair) => pair.querySelector('dt')?.textContent?.trim() === label);

    return match?.querySelector('dd')?.textContent?.trim() ?? '';
  }

  it('should create', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(component).toBeTruthy();
  });

  it('opens with the page head, carrying the section copy', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(text('.kicker')).toContain('SECTION 02 · THE FACILITIES · MARS SURFACE');
    expect(text('h1')).toContain('PROJECTS');
    expect(text('.lede')).toContain('The Colony — seven facilities staked out');
    expect(text('.lede em')).toBe('Walk the regolith.');
  });

  it('counts the facilities it was served, zero-padded like the design', async () => {
    await respondWith(PAYLOAD);

    expect(stat('FACILITIES')).toBe('03');
  });

  it('spans from the earliest year across the payload, not the first entry', async () => {
    await respondWith(PAYLOAD);

    expect(stat('SPAN')).toBe('2019 →');
  });

  it('writes the span in digits, never Roman numerals', async () => {
    // The design sets it as MMXVII. A year a reader has to decode is costume,
    // and the point of the row is to be read at a glance.
    await respondWith(PAYLOAD);

    expect(text('.stats')).not.toContain('MMXVII');
  });

  it('keeps the plate figures as its own copy', async () => {
    // Facts about the plate being surveyed, not about any facility, so these
    // two stay written here rather than derived from the payload.
    await respondWith(PAYLOAD);

    expect(stat('REGION')).toBe('MONS');
    expect(stat('SURVEYED')).toBe('100%');
  });

  it('counts the staked structures in the sector readout', async () => {
    await respondWith(PAYLOAD);

    expect(text('.map-sector')).toContain('THARSIS · 3 STRUCTURES STAKED');
  });

  it('counts only the facilities it can draw', async () => {
    // The structures on the map and the figures above them come from one list,
    // filtered at the boundary, so they cannot disagree about how many there
    // are. The span proves the drop happens before anything is derived: 1999
    // belongs to the facility that was thrown away. The service warns about
    // the drop; its own spec covers the warning.
    const warn = vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    await respondWith([
      project({ url: 'tide-gauge', year_from: 2019 }),
      project({ url: 'ghost', building_id: 'no-such-building', year_from: 1999 }),
    ]);

    expect(stat('FACILITIES')).toBe('01');
    expect(stat('SPAN')).toBe('2019 →');
    expect(text('.map-sector')).toContain('THARSIS · 1 STRUCTURES STAKED');
    warn.mockRestore();
  });

  it('admits it knows nothing when the endpoint serves nothing', async () => {
    // What a reader sees when the endpoint is down. The span is the case worth
    // writing down: `Math.min` of no arguments is `Infinity`, and a head
    // reading `Infinity →` would be worse than a dash.
    await respondWith([]);

    expect(stat('FACILITIES')).toBe('00');
    expect(stat('SPAN')).toBe('—');
    expect(text('.map-sector')).toContain('THARSIS · 0 STRUCTURES STAKED');
  });

  it('stands one structure on the map per staked facility', async () => {
    await respondWith(PAYLOAD);

    expect(pads().length).toBe(3);
    // Inside the canvas, which is the coordinate space the terrain fills —
    // anywhere else and a structure would not scale with the ground under it.
    expect(el.querySelectorAll('.canvas app-facility-pad').length).toBe(3);
  });

  it('moves the selection rather than accumulating it', async () => {
    // One selection exists on the map, and the page is what holds it.
    await respondWith(PAYLOAD);

    pads()[0].querySelector('button')!.click();
    await fixture.whenStable();

    expect(activePads()).toEqual([0]);

    pads()[2].querySelector('button')!.click();
    await fixture.whenStable();

    expect(activePads()).toEqual([2]);
  });

  it('opens one dossier card for the structure that was picked', async () => {
    await respondWith(PAYLOAD);

    expect(el.querySelector('app-facility-inspector')).toBeNull();

    pads()[1].querySelector('button')!.click();
    await fixture.whenStable();

    const cards = el.querySelectorAll('app-facility-inspector');
    expect(cards.length).toBe(1);
    expect(cards[0].querySelector('.fname')?.textContent?.trim()).toBe('Tide Gauge Array');
  });

  it('reports the open card on the structure that opened it', async () => {
    await respondWith(PAYLOAD);

    pads()[1].querySelector('button')!.click();
    await fixture.whenStable();

    const expanded = pads().map((pad) =>
      pad.querySelector('button')?.getAttribute('aria-expanded'),
    );
    expect(expanded).toEqual(['false', 'true', 'false']);
  });

  it('swaps the card rather than stacking a second one', async () => {
    await respondWith(PAYLOAD);

    pads()[0].querySelector('button')!.click();
    await fixture.whenStable();
    pads()[2].querySelector('button')!.click();
    await fixture.whenStable();

    expect(el.querySelectorAll('app-facility-inspector').length).toBe(1);
    expect(activePads()).toEqual([2]);
  });

  it('closes the card on Escape and hands focus back to the structure', async () => {
    // The card is removed from the DOM, so without this the reader's focus
    // would fall to the document body and their place on the map would be lost.
    await respondWith(PAYLOAD);
    const opener = pads()[1].querySelector('button')!;

    opener.click();
    await fixture.whenStable();

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    await fixture.whenStable();

    expect(el.querySelector('app-facility-inspector')).toBeNull();
    expect(document.activeElement).toBe(opener);
  });

  it('closes the card on its × and hands focus back the same way', async () => {
    await respondWith(PAYLOAD);
    const opener = pads()[1].querySelector('button')!;

    opener.click();
    await fixture.whenStable();

    el.querySelector<HTMLButtonElement>('app-facility-inspector .close')!.click();
    await fixture.whenStable();

    expect(el.querySelector('app-facility-inspector')).toBeNull();
    expect(document.activeElement).toBe(opener);
  });

  it('retires the hint once a structure has been picked', async () => {
    // It is instruction text, and the instruction has been followed.
    await respondWith(PAYLOAD);

    expect(el.querySelector('.map-hint')?.classList.contains('is-followed')).toBe(false);

    pads()[0].querySelector('button')!.click();
    await fixture.whenStable();

    expect(el.querySelector('.map-hint')?.classList.contains('is-followed')).toBe(true);
  });

  it('stands no structures when nothing was served', async () => {
    await respondWith([]);

    expect(pads().length).toBe(0);
  });

  it('still draws head, terrain and chrome with nothing served', async () => {
    await respondWith([]);

    expect(text('h1')).toContain('PROJECTS');
    expect(el.querySelector('.city-map .canvas .terrain')).toBeTruthy();
    expect(el.querySelectorAll('.map-legend span').length).toBe(4);
  });

  it('shows the chrome with a dash and zeroes while the request is in flight', () => {
    // No flush: the resource's `defaultValue` is what lets the band draw at all
    // before an answer lands.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(stat('FACILITIES')).toBe('00');
    expect(stat('SPAN')).toBe('—');
  });

  it('draws the terrain inside the canvas, as decoration', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));
    const terrain = el.querySelector<HTMLImageElement>('.city-map .canvas .terrain');

    expect(terrain).toBeTruthy();
    expect(terrain?.getAttribute('src')).toBeTruthy();
    // Empty alt, not a missing one: the ground carries nothing a reader needs.
    expect(terrain?.getAttribute('alt')).toBe('');
  });

  it('prints the legend as the four states and nothing else', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));
    const keys = [...el.querySelectorAll('.map-legend span')].map((n) => n.textContent?.trim());

    // EXPERIMENT is here with no facility on it; the design's fifth key, a
    // construction state its own markup never draws, is not.
    expect(keys).toEqual(['LIVE', 'SHIPPING', 'EXPERIMENT', 'ARCHIVED']);
  });

  it('pins the instrument chrome to all four corners', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(text('.map-meta .compass')).toBe('N');
    expect(text('.map-meta .scale')).toContain('0 ── 2km');
    expect(text('.map-meta .stamp')).toBe('PLATE 02 / 04 · THARSIS COLONY');
    expect(text('.map-coord')).toContain('14.6°N · 184.2°W');
    expect(text('.map-coord')).toContain('ELEV −2.1km · SOL 1042');
    expect(text('.map-hint')).toContain('CLICK ANY STRUCTURE TO INSPECT');
    expect(text('.map-sector')).toContain('ATM 0.6kPa · GRAV 0.38g');
  });

  it('announces none of the chrome', () => {
    // It is instrument dressing around one interactive surface. The structures
    // that land on that surface are what get announced.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));
    const chrome = el.querySelectorAll(
      '.map-meta, .map-coord, .map-hint, .map-legend, .map-sector',
    );

    expect(chrome.length).toBe(5);
    for (const node of chrome) {
      expect(node.getAttribute('role')).toBeNull();
      expect(node.getAttribute('aria-label')).toBeNull();
    }
  });

  it('puts nothing between the head and the map', () => {
    // The other pages below Home open with a status strip; this one does not,
    // because the map's own chrome already reads as instrumentation.
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(el.querySelector('app-status-strip')).toBeNull();
    expect([...el.children].map((n) => n.tagName.toLowerCase())).toEqual([
      'app-page-head',
      'section',
    ]);
  });
});

describe('Projects on a phone', () => {
  let fixture: ComponentFixture<Projects>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /**
   * Stands in for the screen. jsdom has no `matchMedia`, so the real observer
   * would always report a wide screen; this one reports whatever a case sets.
   */
  const phone = new BehaviorSubject(true);
  const queries: string[] = [];

  /** In served order, so the facilities are numbered 01, 02 and 03. */
  const PAYLOAD: ProjectDto[] = [
    project({ url: 'mast', sort_order: 1, building_id: 'order-entry-needle' }),
    project({ url: 'kiln', sort_order: 2, building_id: 'warehouse' }),
    project({ url: 'tide-gauge', sort_order: 3, building_id: 'signal-relay-tower' }),
  ];

  beforeEach(async () => {
    phone.next(true);
    queries.length = 0;

    await TestBed.configureTestingModule({
      imports: [Projects],
      providers: [
        provideTestAppConfig(),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: BreakpointObserver,
          useValue: {
            observe: (query: string) => {
              queries.push(query);

              return phone.pipe(
                map((matches): BreakpointState => ({ matches, breakpoints: { [query]: matches } })),
              );
            },
          },
        },
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Projects);
    el = fixture.nativeElement as HTMLElement;
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  async function respondWith(projects: ProjectDto[]): Promise<void> {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH)).flush({ projects } satisfies ProjectsResponseDto);
    await fixture.whenStable();
  }

  function numbers(): string[] {
    return [...el.querySelectorAll('.roster app-facility-dossier .num')].map(
      (num) => num.textContent?.trim() ?? '',
    );
  }

  it('asks for the same 48rem breakpoint the stylesheets use', () => {
    httpMock.expectOne(testApiUrl(PROJECTS_PATH));

    expect(PHONE_QUERY).toBe('(max-width: 48rem)');
    expect(queries).toEqual([PHONE_QUERY]);
  });

  it('draws no map, no structures and none of its chrome', async () => {
    await respondWith(PAYLOAD);

    expect(el.querySelector('.city-map')).toBeNull();
    expect(el.querySelector('.terrain')).toBeNull();
    expect(el.querySelectorAll('app-facility-pad').length).toBe(0);
    expect(el.querySelector('.map-legend')).toBeNull();
  });

  it('lists one dossier card per facility', async () => {
    await respondWith(PAYLOAD);

    expect(el.querySelectorAll('.roster-list > li > app-facility-dossier').length).toBe(3);
  });

  it('puts the last served facility on top', async () => {
    await respondWith(PAYLOAD);

    expect(numbers()).toEqual(['03', '02', '01']);
  });

  it('gives the listed cards nothing to close', async () => {
    await respondWith(PAYLOAD);

    expect(el.querySelector('.roster .close')).toBeNull();
    expect(el.querySelector('app-facility-inspector')).toBeNull();
  });

  it('lists nothing when nothing was served', async () => {
    await respondWith([]);

    expect(el.querySelectorAll('.roster app-facility-dossier').length).toBe(0);
  });

  it('swaps the list for the map when the screen widens, and back', async () => {
    await respondWith(PAYLOAD);

    phone.next(false);
    await fixture.whenStable();

    expect(el.querySelector('.roster')).toBeNull();
    expect(el.querySelectorAll('.city-map app-facility-pad').length).toBe(3);

    phone.next(true);
    await fixture.whenStable();

    expect(el.querySelector('.city-map')).toBeNull();
    expect(numbers()).toEqual(['03', '02', '01']);
  });
});
