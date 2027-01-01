import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig } from '@app/core/config/testing/provide-test-app-config';
import backgroundSprite from '@station/core/components/building/assets/scene-background.svg';
import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
import { CvsApiService } from '@station/core/data-access/cvs/cvs-api.service';
import { Home } from './home';
import { HOME_BUILDINGS, HOME_PHONE_BUILDING, HOME_SCENE } from './home-buildings';

describe('Home', () => {
  let component: Home;
  let fixture: ComponentFixture<Home>;
  let el: HTMLElement;

  const CV_URL = 'http://api.test/some-cv';
  const cvExists = signal(false);

  beforeEach(async () => {
    cvExists.set(false);
    await TestBed.configureTestingModule({
      imports: [Home],
      // The nearby-stations card fetches its contacts; this spec never answers
      // that request, since what the card renders is its own spec's business.
      // The CV service is a stub, so a test decides whether a CV exists. How
      // the service finds out is its own spec's business.
      providers: [
        provideTestAppConfig(),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: CvsApiService, useValue: { downloadUrl: CV_URL, exists: cvExists } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Home);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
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
    expect(el.querySelector('.lede')?.textContent).toContain('resilient systems');
  });

  it('offers the CV download below the lede when a CV exists', () => {
    cvExists.set(true);
    TestBed.tick();

    const link = el.querySelector<HTMLAnchorElement>('.lede + .cv-link');
    expect(link?.textContent).toContain('DOWNLOAD CV');
    expect(link?.getAttribute('href')).toBe(CV_URL);
  });

  it('offers no CV download when no CV exists', () => {
    expect(el.querySelector('.cv-link')).toBeNull();
  });

  it('renders the scene with the backdrop and every building', () => {
    const scene = el.querySelector('.scene')!;
    expect(scene).toBeTruthy();

    expect(scene.querySelector('.backdrop')?.getAttribute('src')).toBe(backgroundSprite);
    expect(scene.querySelectorAll('app-building').length).toBe(HOME_BUILDINGS.length);
  });

  it('draws each building at the placement Home owns', () => {
    // Placement is Home's data, not the shared catalog's, so asserting it is
    // this spec's job. Home states it in design units; what reaches the DOM is
    // a percentage of the scene box, which is what keeps every building locked
    // to the backdrop's horizon as the scene scales.
    // The generic is explicit rather than asserted: `querySelectorAll` defaults
    // `E` to `Element`, which has no `.style`, and an `as HTMLElement[]` here
    // would be the thing that taught it otherwise — which `--fix` then removes
    // as redundant, taking the inference with it.
    const hosts = Array.from(el.querySelectorAll<HTMLElement>('app-building'));

    HOME_BUILDINGS.forEach((placement, index) => {
      const host = hosts[index];
      expect(Number.parseFloat(host.style.left)).toBeCloseTo(
        (placement.x / HOME_SCENE.width) * 100,
        4,
      );
      expect(Number.parseFloat(host.style.top)).toBeCloseTo(
        (placement.y / HOME_SCENE.height) * 100,
        4,
      );
      expect(Number.parseFloat(host.style.width)).toBeCloseTo(
        (placement.width / HOME_SCENE.width) * 100,
        4,
      );
      expect(Number.parseFloat(host.style.height)).toBeCloseTo(
        (placement.height / HOME_SCENE.height) * 100,
        4,
      );
    });
  });

  it('draws the catalog artwork for each building it places', () => {
    const sprites = Array.from(el.querySelectorAll('app-building img')).map((img) =>
      img.getAttribute('src'),
    );

    expect(sprites).toEqual(
      HOME_BUILDINGS.map((placement) => BUILDINGS[placement.id].sideView.sprite),
    );
  });

  it('marks every building except the phone building as hidden on a phone', () => {
    // The media query that acts on the class is CSS; the spec owns which
    // buildings carry it.
    const hosts = Array.from(el.querySelectorAll('app-building'));

    HOME_BUILDINGS.forEach((placement, index) => {
      expect(hosts[index].classList.contains('off-phone')).toBe(
        placement.id !== HOME_PHONE_BUILDING,
      );
    });
  });

  it('focuses the canvas on the phone building centre', () => {
    const placement = HOME_BUILDINGS.find((building) => building.id === HOME_PHONE_BUILDING)!;
    const canvas = el.querySelector<HTMLElement>('.canvas')!;

    expect(Number.parseFloat(canvas.style.getPropertyValue('--phone-focus'))).toBeCloseTo(
      ((placement.x + placement.width / 2) / HOME_SCENE.width) * 100,
      4,
    );
  });

  it('places the nearby-stations card alongside the scene', () => {
    // What the card itself contains is nearby-stations' own spec to assert.
    expect(el.querySelector('app-nearby-stations')).toBeTruthy();
  });

  it('mounts the control panel below the status strip', () => {
    // The guard against the panel being built and never put on the page. Its
    // contents are the panel's own spec to assert; what matters here is that
    // it exists and that it follows the strip, which is the page's order.
    const sections = Array.from(el.children);
    const strip = el.querySelector('app-status-strip')!;
    const panel = el.querySelector('app-station-control-panel')!;

    expect(panel).toBeTruthy();
    expect(sections.indexOf(panel)).toBeGreaterThan(sections.indexOf(strip));
  });
});
