import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BUILDINGS } from '../buildings-manifest';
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
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('draws the looked-up sprite as a real SVG image element', () => {
    // Guards the `svg:` prefix on the template root: without it Angular builds
    // an HTML <image> element, which renders nothing inside an <svg>.
    const image = el.querySelector('image');
    const warehouse = BUILDINGS.find((building) => building.id === 'warehouse')!;

    expect(image).toBeTruthy();
    expect(image?.namespaceURI).toBe('http://www.w3.org/2000/svg');
    expect(image?.getAttribute('href')).toBe(warehouse.sprite);
    expect(image?.getAttribute('x')).toBe(String(warehouse.x));
    expect(image?.getAttribute('y')).toBe(String(warehouse.y));
    expect(image?.getAttribute('width')).toBe(String(warehouse.width));
    expect(image?.getAttribute('height')).toBe(String(warehouse.height));
  });

  it('switches sprite when buildingId changes', () => {
    fixture.componentRef.setInput('buildingId', 'main-glass-dome');
    fixture.detectChanges();

    const dome = BUILDINGS.find((building) => building.id === 'main-glass-dome')!;
    const image = el.querySelector('image');
    expect(image?.getAttribute('href')).toBe(dome.sprite);
  });
});
