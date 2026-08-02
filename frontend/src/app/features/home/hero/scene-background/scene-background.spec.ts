import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SceneBackground } from './scene-background';

describe('SceneBackground', () => {
  let component: SceneBackground;
  let fixture: ComponentFixture<SceneBackground>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SceneBackground],
    }).compileComponents();

    fixture = TestBed.createComponent(SceneBackground);
    component = fixture.componentInstance;
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('draws the backdrop as real SVG elements', () => {
    // Guards the `svg:` prefix on the template root: without it Angular builds
    // HTML elements named "path"/"rect", which render nothing inside an <svg>.
    const root = el.querySelector('g')!;
    expect(root.namespaceURI).toBe('http://www.w3.org/2000/svg');

    const shapes = root.querySelectorAll('path, rect, circle, ellipse, line, polygon, polyline');
    expect(shapes.length).toBeGreaterThan(50);
    expect(shapes[0].namespaceURI).toBe('http://www.w3.org/2000/svg');
  });

  it('includes the city silhouette, which carries the shared gradient defs', () => {
    expect(el.querySelector('[appCitySilhouette]')).toBeTruthy();
    for (const id of ['sky', 'horizonGlow', 'ground', 'water', 'rp-wall', 'rp-domeglass']) {
      expect(el.querySelector(`#${id}`)).toBeTruthy();
    }
  });
});