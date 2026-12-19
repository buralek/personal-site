import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { HOBBIES_PATH } from '@station/core/data-access/hobbies/hobbies-api.service';
import { HobbiesResponseDto, HobbyDto } from '@station/core/data-access/hobbies/model/hobby.dto';
import { Hobbies } from './hobbies';

/**
 * One hobby's worth of filler, so each case states only what it varies.
 *
 * Typed as the wire DTO, since a spec here stands in for the backend and has
 * to be able to serve a row the backend should never send.
 */
function hobby(overrides: Partial<HobbyDto> = {}): HobbyDto {
  return {
    id: 'reading',
    sort_order: 1,
    name: 'READING',
    full_name: 'THE BOOK',
    myth: 'The Reader — a book left open, glasses resting.',
    right_ascension: '13h 41m',
    magnitude: 3.4,
    ...overrides,
  };
}

describe('Hobbies', () => {
  let fixture: ComponentFixture<Hobbies>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /** The brightest is deliberately not the first entry. */
  const PAYLOAD: HobbyDto[] = [
    hobby({ id: 'reading', full_name: 'THE BOOK', magnitude: 3.4 }),
    hobby({ id: 'dungeons-and-dragons', full_name: 'D20', magnitude: 1.5 }),
    hobby({ id: 'plants', full_name: 'THE FERN', magnitude: 2.2 }),
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Hobbies],
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Hobbies);
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /** Answers the page's one request, then waits for the render it triggers. */
  async function respondWith(hobbies: HobbyDto[]): Promise<void> {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH)).flush({ hobbies } satisfies HobbiesResponseDto);
    await fixture.whenStable();
  }

  /** Collapses the whitespace a template adds, so copy can be compared whole. */
  function text(selector: string): string {
    return el.querySelector(selector)?.textContent?.replace(/\s+/g, ' ').trim() ?? '';
  }

  /** The figure printed under one stat label. */
  function stat(label: string): string {
    const pairs = [...el.querySelectorAll('.stats .stat')];
    const match = pairs.find((pair) => pair.querySelector('dt')?.textContent?.trim() === label);

    return match?.querySelector('dd')?.textContent?.trim() ?? '';
  }

  it('opens with the star atlas head', () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH));

    expect(text('.kicker')).toBe('SECTION 03 · EXHIBIT C · THE STAR ATLAS');
    expect(text('h1')).toContain('HOBBIES');
    expect(text('.lede em')).toBe('Bring binoculars.');
  });

  it('counts the hobbies it was served, zero-padded like the design', async () => {
    await respondWith(PAYLOAD);

    expect(stat('CHARTED')).toBe('03');
    expect(text('.strip .center')).toBe('3 CONSTELLATIONS · ALL ABOVE THE HORIZON');
  });

  it('names the lowest magnitude as the brightest, not the first entry', async () => {
    await respondWith(PAYLOAD);

    expect(stat('BRIGHTEST')).toBe('D20 m1.5');
  });

  it('breaks a tie on magnitude in favour of the first served', async () => {
    await respondWith([
      hobby({ id: 'reading', full_name: 'THE BOOK', magnitude: 1.5 }),
      hobby({ id: 'plants', full_name: 'THE FERN', magnitude: 1.5 }),
    ]);

    expect(stat('BRIGHTEST')).toBe('THE BOOK m1.5');
  });

  it('keeps the observatory figures as its own copy', async () => {
    await respondWith(PAYLOAD);

    expect(stat('ZENITH')).toBe('22:14');
    expect(stat('SKY')).toBe('CLEAR');
  });

  it('counts a hobby the catalog has no sky for, and may name it brightest', async () => {
    // A hobby without artwork is still a hobby: it is charted over an empty
    // sky, so every figure derived from the list includes it.
    await respondWith([
      hobby({ id: 'reading', full_name: 'THE BOOK', magnitude: 3.4 }),
      hobby({ id: 'no-such-sky', full_name: 'GHOST', magnitude: 0.1 }),
    ]);

    expect(stat('CHARTED')).toBe('02');
    expect(stat('BRIGHTEST')).toBe('GHOST m0.1');
    expect(text('.strip .center')).toBe('2 CONSTELLATIONS · ALL ABOVE THE HORIZON');
  });

  it('admits it knows nothing when the endpoint serves nothing', async () => {
    await respondWith([]);

    expect(stat('CHARTED')).toBe('00');
    expect(stat('BRIGHTEST')).toBe('—');
    expect(text('.strip .center')).toBe('0 CONSTELLATIONS · ALL ABOVE THE HORIZON');
  });

  it('carries the observatory strip with nothing on its right', () => {
    httpMock.expectOne(testApiUrl(HOBBIES_PATH));

    expect(text('.strip .pip')).toBe('OBSERVATORY OPEN');
    expect(el.querySelector('.strip .right')).toBeNull();
  });

  it('draws one chart per served hobby, in payload order', async () => {
    await respondWith(PAYLOAD);

    const atlas = el.querySelector('.atlas-wrap ul.atlas');
    const charts = [...el.querySelectorAll('ul.atlas > li > app-star-chart')];

    expect(atlas?.getAttribute('role')).toBe('list');
    expect(atlas?.children.length).toBe(PAYLOAD.length);
    expect(charts.map((chart) => chart.querySelector('.cfull')?.textContent?.trim())).toEqual([
      'THE BOOK',
      'D20',
      'THE FERN',
    ]);
  });

  it('draws a chart for a hobby the catalog has no sky for', async () => {
    await respondWith([hobby({ id: 'reading' }), hobby({ id: 'no-such-sky' })]);

    expect(el.querySelectorAll('ul.atlas > li').length).toBe(2);
  });
});
