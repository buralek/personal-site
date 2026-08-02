import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CitySilhouette } from './city-silhouette';

describe('CitySilhouette', () => {
  let component: CitySilhouette;
  let fixture: ComponentFixture<CitySilhouette>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CitySilhouette],
    }).compileComponents();

    fixture = TestBed.createComponent(CitySilhouette);
    component = fixture.componentInstance;
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('draws the background skyline as real SVG elements', () => {
    // Guards the `svg:` prefix on the template root: without it Angular builds
    // HTML elements named "path"/"rect", which render nothing inside an <svg>.
    const root = el.querySelector('g')!;
    expect(root.namespaceURI).toBe('http://www.w3.org/2000/svg');
    expect(root.querySelectorAll('rect').length).toBe(13);
  });

  it('provides every shared gradient the scene paints with', () => {
    // This component is the single home of the scene's <defs>; a missing id
    // here means some url(#…) fill elsewhere silently paints nothing.
    expect(el.querySelector('defs')).toBeTruthy();
    for (const id of [
      'sky',
      'horizonGlow',
      'ground',
      'water',
      'silh',
      'silhDome',
      'winGlow',
      'moonShade',
      'rp-silh',
      'rp-dome',
      'rp-wall',
      'rp-domeglass',
    ]) {
      expect(el.querySelector(`#${id}`)).toBeTruthy();
    }
  });
});