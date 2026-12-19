import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EMPTY_SKY, HOBBY_SKIES } from '@station/core/components/hobbies-sky/hobbies-sky-catalog';
import { Hobby } from '@station/core/data-access/hobbies/model/hobby.model';
import { StarChart } from './star-chart';

/** Values nothing else in the app knows, so what renders came from the input. */
const HOBBY: Hobby = {
  id: 'plants',
  sort_order: 7,
  number: '42',
  name: 'KITE FLYING',
  full_name: 'THE STRING',
  myth: 'The Kite — tethered, and pulling anyway.',
  right_ascension: '01h 02m',
  magnitude: 4.2,
};

describe('StarChart', () => {
  let fixture: ComponentFixture<StarChart>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StarChart],
    }).compileComponents();

    fixture = TestBed.createComponent(StarChart);
    fixture.componentRef.setInput('hobby', HOBBY);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  /** Collapses the whitespace a template adds, so copy can be compared whole. */
  function text(selector: string): string {
    return el.querySelector(selector)?.textContent?.replace(/\s+/g, ' ').trim() ?? '';
  }

  it('captions the chart with every field of its hobby', () => {
    expect(text('figcaption .cname')).toBe('KITE FLYING.');
    expect(text('figcaption .cfull')).toBe('THE STRING');
    expect(text('figcaption .cmyth')).toBe('The Kite — tethered, and pulling anyway.');
    // The meta lines are split by `<br />` alone, which `textContent` drops,
    // so each line is checked on its own.
    const meta = el.querySelector('figcaption .cmeta');
    const lines = [...(meta?.childNodes ?? [])]
      .map((node) => node.textContent?.replace(/\s+/g, ' ').trim() ?? '')
      .filter((line) => line !== '');

    expect(lines).toEqual(['№ 42', '01h 02m', 'm 4.2']);
  });

  it("draws the hobby's own sky", () => {
    const image = el.querySelector('.sky app-hobbies-sky img');

    expect(image?.getAttribute('src')).toBe(HOBBY_SKIES['plants'].sprite);
  });

  it("prints the hobby's number over the sky, hidden from screen readers", () => {
    // The caption already says it; heard twice it would read as two numbers.
    const label = el.querySelector('.sky .sky-number');

    expect(text('.sky .sky-number')).toBe('№ 42');
    expect(label?.getAttribute('aria-hidden')).toBe('true');
  });

  it('charts a hobby the catalog has no sky for, number and caption included', async () => {
    fixture.componentRef.setInput('hobby', { ...HOBBY, id: 'no-such-sky' });
    await fixture.whenStable();

    expect(el.querySelector('.sky app-hobbies-sky img')?.getAttribute('src')).toBe(
      EMPTY_SKY.sprite,
    );
    expect(text('.sky .sky-number')).toBe('№ 42');
    expect(text('figcaption .cname')).toBe('KITE FLYING.');
    expect(text('figcaption .cfull')).toBe('THE STRING');
  });

  it('frames the card with four decorative brackets', () => {
    const brackets = [...el.querySelectorAll('figure > .bracket')];

    expect(brackets.length).toBe(4);
    expect(brackets.every((bracket) => bracket.getAttribute('aria-hidden') === 'true')).toBe(true);
  });

  it('is a figure to read, with nothing to focus', () => {
    const focusable = el.querySelectorAll('a, button, input, select, textarea, [tabindex]');

    expect(focusable.length).toBe(0);
  });
});
