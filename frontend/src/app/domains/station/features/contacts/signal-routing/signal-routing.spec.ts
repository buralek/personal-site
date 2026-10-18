import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SignalRouting } from './signal-routing';

describe('SignalRouting', () => {
  let fixture: ComponentFixture<SignalRouting>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [SignalRouting] }).compileComponents();

    fixture = TestBed.createComponent(SignalRouting);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  function stages(): HTMLElement[] {
    return Array.from(el.querySelectorAll<HTMLElement>('li.stage'));
  }

  function textOf(selector: string): string[] {
    // Optional rather than asserted: a stage missing the element makes the
    // comparison below fail with a readable diff, where a `!` would throw a
    // TypeError from inside a helper and name neither the stage nor the field.
    return stages().map((stage) => stage.querySelector(selector)?.textContent?.trim() ?? '');
  }

  it('walks the message through six stages, in order', () => {
    expect(textOf('.name')).toEqual(['YOU', 'TRANSMIT', 'INBOX', 'TRIAGE', 'REPLY', 'YOU']);
  });

  it('labels every stage with what happens there', () => {
    expect(textOf('.detail')).toEqual([
      'INPUT',
      'ENCRYPTED',
      'HAARLEM · STN',
      '06:00 · 18:00',
      '< 72h MEDIAN',
      'OUTPUT',
    ]);
  });

  it('marks the reader as both ends of the round trip', () => {
    // The darker fill is a fact about whose box it is, so it is asserted on
    // the flag rather than on a computed colour.
    expect(stages().map((stage) => stage.classList.contains('you'))).toEqual([
      true,
      false,
      false,
      false,
      false,
      true,
    ]);
  });

  it('is a sequence a screen reader can read', () => {
    const list = el.querySelector('ol')!;

    // An ordered list, not a picture of one: the strip is decorative in
    // aggregate but every word in it is worth hearing.
    expect(list.getAttribute('role')).toBe('list');
    expect(list.getAttribute('aria-hidden')).toBeNull();
    expect(el.querySelector(`#${list.getAttribute('aria-labelledby')}`)?.textContent).toContain(
      'SIGNAL ROUTING',
    );
  });

  it('renders the labels as text, not as artwork', () => {
    // The whole reason this is not the design's inline <svg>: text that can be
    // selected, found in the page and scaled with the reader's font settings.
    expect(el.querySelector('svg')).toBeNull();
    expect(el.textContent).toContain('HAARLEM · STN');
  });

  // The dashed run and its arrowhead are `::after` / `::before` on the stages,
  // keyed on `:not(:last-child)` and `.stage + .stage` — so "the last stage
  // trails no arrow" is a CSS fact with no DOM to assert. It is on the step's
  // checked-by-eye list instead.
});
