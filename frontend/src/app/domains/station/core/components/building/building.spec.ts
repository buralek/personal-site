import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BUILDINGS } from './buildings-catalog';
import { Building } from './building';

/** An arbitrary scene box, so the percentage maths is visible in the numbers. */
const SCENE = { width: 1440, height: 600 };

describe('Building', () => {
  let fixture: ComponentFixture<Building>;
  let host: HTMLElement;

  /** The host's own placement, read back off the inline styles it sets. */
  function placement() {
    return {
      left: Number.parseFloat(host.style.left),
      top: Number.parseFloat(host.style.top),
      width: Number.parseFloat(host.style.width),
      height: Number.parseFloat(host.style.height),
    };
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Building],
    }).compileComponents();

    fixture = TestBed.createComponent(Building);
    fixture.componentRef.setInput('buildingId', 'warehouse');
    fixture.componentRef.setInput('sceneWidth', SCENE.width);
    fixture.componentRef.setInput('sceneHeight', SCENE.height);
    host = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('draws the looked-up sprite, labelled with the artwork name', () => {
    const image = host.querySelector('img');

    expect(image).toBeTruthy();
    expect(image?.getAttribute('src')).toBe(BUILDINGS['warehouse'].sideView.sprite);
    expect(image?.getAttribute('alt')).toBe(BUILDINGS['warehouse'].name);
  });

  it("falls back to the artwork's natural size at the origin", () => {
    const warehouse = BUILDINGS['warehouse'].sideView;
    const { left, top, width, height } = placement();

    expect(left).toBeCloseTo(0, 4);
    expect(top).toBeCloseTo(0, 4);
    expect(width).toBeCloseTo((warehouse.width / SCENE.width) * 100, 4);
    expect(height).toBeCloseTo((warehouse.height / SCENE.height) * 100, 4);
  });

  it('draws at the placement the scene supplies, as a percentage of the scene box', () => {
    // The whole point of the catalog/placement split: the same building is
    // placeable anywhere, so these numbers come from the consumer, not lookup.
    // They arrive in the scene's design units and are converted here, which is
    // what lets the scene scale as one piece.
    fixture.componentRef.setInput('x', 69.3);
    fixture.componentRef.setInput('y', 419.9);
    fixture.componentRef.setInput('width', 149.4);
    fixture.componentRef.setInput('height', 120.1);
    fixture.detectChanges();

    const { left, top, width, height } = placement();

    expect(left).toBeCloseTo((69.3 / SCENE.width) * 100, 4);
    expect(top).toBeCloseTo((419.9 / SCENE.height) * 100, 4);
    expect(width).toBeCloseTo((149.4 / SCENE.width) * 100, 4);
    expect(height).toBeCloseTo((120.1 / SCENE.height) * 100, 4);
  });

  it('honours a non-uniform placement rather than the artwork ratio', () => {
    // A scene may deliberately squash a building; the image filling the host
    // box is what lets it, and Home relies on it for the order-entry needle.
    fixture.componentRef.setInput('buildingId', 'order-entry-needle');
    fixture.componentRef.setInput('width', 160);
    fixture.componentRef.setInput('height', 171.6);
    fixture.detectChanges();

    const natural = BUILDINGS['order-entry-needle'].sideView;
    const { width, height } = placement();

    expect(height).toBeCloseTo((171.6 / SCENE.height) * 100, 4);
    // Proof it is not just echoing the artwork: 171.6 is not the natural 195.
    expect(height).not.toBeCloseTo((natural.height / SCENE.height) * 100, 4);
    expect(width).toBeCloseTo((160 / SCENE.width) * 100, 4);
  });

  it('rescales when the scene box changes, not just when placement does', () => {
    // Guards the conversion itself: the same design-unit placement must land at
    // a different percentage in a differently-proportioned scene.
    fixture.componentRef.setInput('x', 720);
    fixture.componentRef.setInput('sceneWidth', 2880);
    fixture.detectChanges();

    expect(placement().left).toBeCloseTo(25, 4);
  });

  it('switches sprite when buildingId changes', () => {
    fixture.componentRef.setInput('buildingId', 'main-glass-dome');
    fixture.detectChanges();

    const image = host.querySelector('img');
    expect(image?.getAttribute('src')).toBe(BUILDINGS['main-glass-dome'].sideView.sprite);
  });

  it('draws the side view, never the isometric one', () => {
    // The map draws the angled view straight from the catalog; this component
    // is the horizon's, and swapping the two would go unnoticed in a spec that
    // only asserted "some sprite was drawn".
    const image = host.querySelector('img');

    expect(image?.getAttribute('src')).not.toBe(BUILDINGS['warehouse'].isometric.sprite);
  });
});
