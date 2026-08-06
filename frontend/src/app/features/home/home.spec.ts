import { ComponentFixture, TestBed } from '@angular/core/testing';

import backgroundSprite from '../../shared/buildings/assets/scene-background.svg';
import { BUILDINGS } from '../../shared/buildings/buildings-manifest';
import { Home } from './home';

describe('Home', () => {
  let component: Home;
  let fixture: ComponentFixture<Home>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Home],
    }).compileComponents();

    fixture = TestBed.createComponent(Home);
    component = fixture.componentInstance;
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the hero and the status strip', () => {
    expect(el.querySelector('section.hero')).toBeTruthy();
    expect(el.querySelector('.strip .pip')?.textContent).toContain('SIGNAL LIVE');
  });

  it('renders the overlay title and lede', () => {
    expect(el.querySelector('h1')?.textContent).toContain('BURASHNIKOV');
    expect(el.querySelector('.lede')?.textContent).toContain('realtime systems');
  });

  it('renders the scene svg with the backdrop and every building', () => {
    const scene = el.querySelector('svg.scene')!;
    expect(scene).toBeTruthy();

    const images = scene.querySelectorAll('image');
    // One image for the backdrop, one per manifest building.
    expect(images.length).toBe(1 + BUILDINGS.length);
    expect(images[0].getAttribute('href')).toBe(backgroundSprite);
  });

  it('places each building inside the scene svg as a real SVG group', () => {
    // Regression guard: element-selector hosts are unknown elements in SVG
    // content, so the browser skips them and everything inside them. Each
    // building must be a genuine SVGGElement in the SVG namespace.
    const scene = el.querySelector('svg.scene')!;
    const hosts = scene.querySelectorAll('[appBuilding]');
    expect(hosts.length).toBe(BUILDINGS.length);
    for (const host of Array.from(hosts)) {
      expect(host.namespaceURI).toBe('http://www.w3.org/2000/svg');
      expect(host.tagName).toBe('g');
    }
  });

  it('places the nearby-stations card alongside the scene', () => {
    // What the card itself contains is nearby-stations' own spec to assert.
    expect(el.querySelector('app-nearby-stations')).toBeTruthy();
  });
});
