import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BUILDINGS } from '../buildings-catalog';
import { Building } from './building';

describe('Building', () => {
  let fixture: ComponentFixture<Building>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Building],
    }).compileComponents();

    fixture = TestBed.createComponent(Building);
    fixture.componentRef.setInput('buildingId', 'warehouse');
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('draws the looked-up sprite as a real SVG image element', () => {
    // Guards the `svg:` prefix on the template root: without it Angular builds
    // an HTML <image> element, which renders nothing inside an <svg>.
    const image = el.querySelector('image');

    expect(image).toBeTruthy();
    expect(image?.namespaceURI).toBe('http://www.w3.org/2000/svg');
    expect(image?.getAttribute('href')).toBe(BUILDINGS['warehouse'].sprite);
  });

  it("falls back to the artwork's natural size at the origin", () => {
    const warehouse = BUILDINGS['warehouse'];
    const image = el.querySelector('image');

    expect(image?.getAttribute('x')).toBe('0');
    expect(image?.getAttribute('y')).toBe('0');
    expect(image?.getAttribute('width')).toBe(String(warehouse.width));
    expect(image?.getAttribute('height')).toBe(String(warehouse.height));
  });

  it('draws at the placement the scene supplies', () => {
    // The whole point of the catalog/placement split: the same building is
    // placeable anywhere, so these numbers come from the consumer, not lookup.
    fixture.componentRef.setInput('x', 69.3);
    fixture.componentRef.setInput('y', 419.9);
    fixture.componentRef.setInput('width', 149.4);
    fixture.componentRef.setInput('height', 120.1);
    fixture.detectChanges();

    const image = el.querySelector('image');
    expect(image?.getAttribute('x')).toBe('69.3');
    expect(image?.getAttribute('y')).toBe('419.9');
    expect(image?.getAttribute('width')).toBe('149.4');
    expect(image?.getAttribute('height')).toBe('120.1');
  });

  it('honours a non-uniform placement rather than the artwork ratio', () => {
    // A scene may deliberately squash a building; preserveAspectRatio="none"
    // is what lets it, and Home relies on it for the order-entry needle.
    fixture.componentRef.setInput('buildingId', 'order-entry-needle');
    fixture.componentRef.setInput('width', 160);
    fixture.componentRef.setInput('height', 171.6);
    fixture.detectChanges();

    const image = el.querySelector('image');
    expect(image?.getAttribute('height')).toBe('171.6');
    expect(image?.getAttribute('preserveAspectRatio')).toBe('none');
  });

  it('switches sprite when buildingId changes', () => {
    fixture.componentRef.setInput('buildingId', 'main-glass-dome');
    fixture.detectChanges();

    const image = el.querySelector('image');
    expect(image?.getAttribute('href')).toBe(BUILDINGS['main-glass-dome'].sprite);
  });
});
