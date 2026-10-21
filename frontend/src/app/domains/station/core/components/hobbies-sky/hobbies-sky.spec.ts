import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HOBBY_SKIES } from './hobbies-sky-catalog';
import { HobbiesSky } from './hobbies-sky';

describe('HobbiesSky', () => {
  let fixture: ComponentFixture<HobbiesSky>;
  let host: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HobbiesSky],
    }).compileComponents();

    fixture = TestBed.createComponent(HobbiesSky);
    fixture.componentRef.setInput('skyId', 'reading');
    host = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  it('draws the looked-up sprite, labelled with the sky name', () => {
    const image = host.querySelector('img');

    expect(image?.getAttribute('src')).toBe(HOBBY_SKIES['reading'].sprite);
    expect(image?.getAttribute('alt')).toBe(HOBBY_SKIES['reading'].name);
  });

  it("takes its shape from the artwork's natural size", () => {
    const sky = HOBBY_SKIES['reading'];

    expect(host.style.aspectRatio).toBe(`${sky.width} / ${sky.height}`);
  });

  it('switches sprite when skyId changes', () => {
    fixture.componentRef.setInput('skyId', 'plants');
    fixture.detectChanges();

    expect(host.querySelector('img')?.getAttribute('src')).toBe(HOBBY_SKIES['plants'].sprite);
  });
});
