import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MainGlassDome } from './main-glass-dome';

describe('MainGlassDome', () => {
  let component: MainGlassDome;
  let fixture: ComponentFixture<MainGlassDome>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MainGlassDome],
    }).compileComponents();

    fixture = TestBed.createComponent(MainGlassDome);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('draws its shapes as real SVG elements', () => {
    // Guards the `svg:` prefix on the template root: without it Angular builds
    // HTML elements named "path"/"rect", which render nothing inside an <svg>.
    const root = fixture.nativeElement.querySelector('g');
    expect(root).toBeTruthy();
    expect(root.namespaceURI).toBe('http://www.w3.org/2000/svg');

    const shapes = root.querySelectorAll('path, rect, circle, ellipse, line, polygon, polyline');
    expect(shapes.length).toBeGreaterThan(500);
    expect(shapes[0].namespaceURI).toBe('http://www.w3.org/2000/svg');
  });
});
