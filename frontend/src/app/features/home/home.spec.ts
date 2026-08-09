import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import backgroundSprite from '../../shared/buildings/assets/scene-background.svg';
import { Home } from './home';
import { HOME_BUILDINGS } from './home-buildings';

describe('Home', () => {
  let component: Home;
  let fixture: ComponentFixture<Home>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Home],
      // The nearby-stations card fetches its contacts; this spec never answers
      // that request, since what the card renders is its own spec's business.
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Home);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the main section and the status strip', () => {
    expect(el.querySelector('section.main')).toBeTruthy();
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
    // One image for the backdrop, one per building this scene places.
    expect(images.length).toBe(1 + HOME_BUILDINGS.length);
    expect(images[0].getAttribute('href')).toBe(backgroundSprite);
  });

  it('draws each building at the placement Home owns', () => {
    // Placement is Home's data, not the shared catalog's, so asserting it is
    // this spec's job: the scene svg positions the buildings on its horizon.
    const scene = el.querySelector('svg.scene')!;
    // Skip the backdrop, which is the first <image> in the scene.
    const images = Array.from(scene.querySelectorAll('image')).slice(1);

    HOME_BUILDINGS.forEach((placement, index) => {
      const image = images[index];
      expect(image.getAttribute('x')).toBe(String(placement.x));
      expect(image.getAttribute('y')).toBe(String(placement.y));
      expect(image.getAttribute('width')).toBe(String(placement.width));
      expect(image.getAttribute('height')).toBe(String(placement.height));
    });
  });

  it('places each building inside the scene svg as a real SVG group', () => {
    // Regression guard: element-selector hosts are unknown elements in SVG
    // content, so the browser skips them and everything inside them. Each
    // building must be a genuine SVGGElement in the SVG namespace.
    const scene = el.querySelector('svg.scene')!;
    const hosts = scene.querySelectorAll('[appBuilding]');
    expect(hosts.length).toBe(HOME_BUILDINGS.length);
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
