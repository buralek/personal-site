import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Projects } from './projects';

describe('Projects', () => {
  let fixture: ComponentFixture<Projects>;
  let el: HTMLElement;

  /** Collapses the whitespace a template adds, so copy can be compared whole. */
  function text(selector: string): string {
    return (el.querySelector(selector)?.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Projects],
    }).compileComponents();

    fixture = TestBed.createComponent(Projects);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('opens with the page head, carrying the section copy', () => {
    expect(text('.kicker')).toContain('SECTION 02 · THE FACILITIES · MARS SURFACE');
    expect(text('h1')).toContain('PROJECTS');
    expect(text('.lede')).toContain('The Tharsis colony — seven facilities staked out');
    expect(text('.lede em')).toBe('Walk the regolith.');
  });

  it('shows the four figures beside the heading', () => {
    const labels = [...el.querySelectorAll('.stats dt')].map((n) => n.textContent?.trim());
    const values = [...el.querySelectorAll('.stats dd')].map((n) => n.textContent?.trim());

    expect(labels).toEqual(['FACILITIES', 'REGION', 'SURVEYED', 'SPAN']);
    expect(values).toEqual(['07', 'MONS', '100%', '2017 →']);
  });

  it('writes the span in digits, never Roman numerals', () => {
    // The design sets it as MMXVII. A year a reader has to decode is costume,
    // and the point of the row is to be read at a glance.
    expect(text('.stats')).not.toContain('MMXVII');
  });

  it('draws the terrain inside the canvas, as decoration', () => {
    const terrain = el.querySelector<HTMLImageElement>('.city-map .canvas .terrain');

    expect(terrain).toBeTruthy();
    expect(terrain?.getAttribute('src')).toBeTruthy();
    // Empty alt, not a missing one: the ground carries nothing a reader needs.
    expect(terrain?.getAttribute('alt')).toBe('');
  });

  it('prints the legend as the four states and nothing else', () => {
    const keys = [...el.querySelectorAll('.map-legend span')].map((n) => n.textContent?.trim());

    // EXPERIMENT is here with no facility on it; the design's fifth key, a
    // construction state its own markup never draws, is not.
    expect(keys).toEqual(['LIVE', 'SHIPPING', 'EXPERIMENT', 'ARCHIVED']);
  });

  it('pins the instrument chrome to all four corners', () => {
    expect(text('.map-meta .compass')).toBe('N');
    expect(text('.map-meta .scale')).toContain('0 ── 2km');
    expect(text('.map-meta .stamp')).toBe('PLATE 02 / 04 · THARSIS COLONY');
    expect(text('.map-coord')).toContain('14.6°N · 184.2°W');
    expect(text('.map-coord')).toContain('ELEV −2.1km · SOL 1042');
    expect(text('.map-hint')).toContain('CLICK ANY STRUCTURE TO INSPECT');
    expect(text('.map-sector')).toContain('THARSIS · 7 STRUCTURES STAKED');
    expect(text('.map-sector')).toContain('ATM 0.6kPa · GRAV 0.38g');
  });

  it('announces none of the chrome', () => {
    // It is instrument dressing around one interactive surface. The structures
    // that land on that surface are what get announced.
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
    expect(el.querySelector('app-status-strip')).toBeNull();

    const sections = [...el.children].map((n) => n.tagName.toLowerCase());
    expect(sections).toEqual(['app-page-head', 'section']);
  });
});
