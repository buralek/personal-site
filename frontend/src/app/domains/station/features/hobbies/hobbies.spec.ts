import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Hobbies } from './hobbies';

describe('Hobbies', () => {
  let fixture: ComponentFixture<Hobbies>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Hobbies],
    }).compileComponents();

    fixture = TestBed.createComponent(Hobbies);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  /** Collapses the whitespace a template adds, so copy can be compared whole. */
  function text(selector: string): string {
    return el.querySelector(selector)?.textContent?.replace(/\s+/g, ' ').trim() ?? '';
  }

  /** The figure printed under one stat label. */
  function stat(label: string): string {
    const pairs = [...el.querySelectorAll('.stats .stat')];
    const match = pairs.find((pair) => pair.querySelector('dt')?.textContent?.trim() === label);

    return match?.querySelector('dd')?.textContent?.trim() ?? '';
  }

  it('opens with the star atlas head', () => {
    expect(text('.kicker')).toBe('SECTION 03 · EXHIBIT C · THE STAR ATLAS');
    expect(text('h1')).toContain('HOBBIES');
    expect(text('.lede em')).toBe('Bring binoculars.');
  });

  it('shows the four stats beside the heading', () => {
    expect(stat('CHARTED')).toBe('09');
    expect(stat('BRIGHTEST')).toBe('D20 m1.5');
    expect(stat('ZENITH')).toBe('22:14');
    expect(stat('SKY')).toBe('CLEAR');
  });

  it('carries the observatory strip with nothing on its right', () => {
    expect(text('.strip .pip')).toBe('OBSERVATORY OPEN');
    expect(text('.strip .center')).toBe('9 CONSTELLATIONS · ALL ABOVE THE HORIZON');
    expect(el.querySelector('.strip .right')).toBeNull();
  });

  it('lays out an atlas list, empty until charts are drawn', () => {
    const atlas = el.querySelector('.atlas-wrap ul.atlas');

    expect(atlas?.getAttribute('role')).toBe('list');
    expect(atlas?.children.length).toBe(0);
  });
});
