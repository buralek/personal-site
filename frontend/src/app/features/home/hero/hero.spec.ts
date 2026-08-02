import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Hero } from './hero';

describe('Hero', () => {
  let component: Hero;
  let fixture: ComponentFixture<Hero>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Hero],
    }).compileComponents();

    fixture = TestBed.createComponent(Hero);
    component = fixture.componentInstance;
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the overlay title and lede', () => {
    expect(el.querySelector('h1')?.textContent).toContain('BURASHNIKOV');
    expect(el.querySelector('.lede')?.textContent).toContain('realtime systems');
  });

  // Queried by each component's own attribute selector, so a renamed or broken
  // selector fails these tests instead of silently detaching the component.
  const buildingSelectors = [
    'appCitySilhouette',
    'appOrderEntryNeedle',
    'appMainGlassDome',
    'appWarehouse',
    'appEnergyManagementSystem',
    'appGeodesicSurveyVessel',
  ];

  it('renders the scene svg with all buildings and the city silhouette', () => {
    expect(el.querySelector('svg.scene')).toBeTruthy();
    for (const selector of buildingSelectors) {
      expect(el.querySelector(`[${selector}]`)).toBeTruthy();
    }
  });

  it('places each building inside the scene svg as a real SVG group', () => {
    // Regression guard: element-selector hosts (<app-warehouse />) are unknown
    // elements in SVG content, so the browser skips them and everything inside
    // them. Each building must be a genuine SVGGElement in the SVG namespace.
    const scene = el.querySelector('svg.scene')!;
    for (const selector of buildingSelectors) {
      const host = scene.querySelector(`[${selector}]`);
      expect(host?.namespaceURI).toBe('http://www.w3.org/2000/svg');
      expect(host?.tagName).toBe('g');
    }
  });

  it('resolves the shared gradient defs the scene paints with', () => {
    // The defs live in city-silhouette; if its subtree is skipped, every
    // url(#…) fill in the scene silently paints nothing.
    const scene = el.querySelector('svg.scene')!;
    for (const id of ['sky', 'horizonGlow', 'ground', 'water', 'rp-wall', 'rp-domeglass']) {
      expect(scene.querySelector(`#${id}`)).toBeTruthy();
    }
  });

  it('renders the reserved slot contact links', () => {
    const links: HTMLAnchorElement[] = Array.from(el.querySelectorAll('.slot-contacts a'));
    expect(links.map((a) => a.getAttribute('href'))).toEqual([
      'mailto:buralek91@gmail.com',
      'https://github.com/buralek',
      'https://linkedin.com/in/aleksandr-burashnikov',
    ]);
  });
});
