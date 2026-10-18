import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageHead } from './page-head';

@Component({
  imports: [PageHead],
  template: `
    <app-page-head kicker="SECTION 04 · OPEN FREQUENCY" heading="TRANSMISSION" [lede]="lede">
      <img headArt class="art" [src]="art" alt="" />
    </app-page-head>
  `,
})
class HostWithoutEmphasis {
  protected readonly lede = 'The station is listening.';
  /**
   * Bound rather than written as a literal `src`, which is also how a real
   * page supplies its artwork: an imported asset's URL is only known at
   * runtime. The value itself is never loaded — these cases are about what the
   * band projects, not about the drawing.
   */
  protected readonly art = 'head-comet.svg';
}

describe('PageHead', () => {
  let fixture: ComponentFixture<HostWithoutEmphasis>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HostWithoutEmphasis],
    }).compileComponents();

    fixture = TestBed.createComponent(HostWithoutEmphasis);
    await fixture.whenStable();
    el = fixture.nativeElement as HTMLElement;
  });

  it('should create', () => {
    expect(el.querySelector('.page-head')).toBeTruthy();
  });

  it('renders the kicker and the lede it was given', () => {
    expect(el.querySelector('.kicker')?.textContent).toContain('SECTION 04');
    expect(el.querySelector('.lede')?.textContent).toContain('The station is listening.');
  });

  it('renders the heading with the coral full stop the design ends it on', () => {
    const heading = el.querySelector('h1')!;

    expect(heading.textContent).toContain('TRANSMISSION');
    // The dot is its own element so it can be coloured apart from the word.
    expect(heading.querySelector('.dot')?.textContent).toBe('.');
  });

  it('omits the emphasis element when no emphasis is given', () => {
    expect(el.querySelector('.lede em')).toBeNull();
  });

  it('projects artwork into the band', () => {
    expect(el.querySelector('.page-head .art')).toBeTruthy();
  });

  it('renders no stats list when no stats are given', () => {
    // An empty `<dl>` would still draw its own left-hand rule, hanging off the
    // side of the heading with nothing after it.
    expect(el.querySelector('dl.stats')).toBeNull();
  });

  it('renders no sky graphic', () => {
    // The mock styles a `.head-sky` of its own and draws it nowhere. This band
    // keeps the station's sky, so there is nothing to reconstruct from the
    // leftover CSS.
    expect(el.querySelector('.head-sky')).toBeNull();
  });
});

@Component({
  imports: [PageHead],
  template: `
    <app-page-head kicker="K" heading="H" lede="Plain part." ledeEmphasis="The coral part" />
  `,
})
class HostWithEmphasis {}

describe('PageHead lede emphasis', () => {
  it('sets the closing phrase apart inside the lede', async () => {
    await TestBed.configureTestingModule({
      imports: [HostWithEmphasis],
    }).compileComponents();

    const fixture = TestBed.createComponent(HostWithEmphasis);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;

    expect(el.querySelector('.lede em')?.textContent).toContain('The coral part');
    // Both halves live in one paragraph — the emphasis is part of the sentence.
    expect(el.querySelector('.lede')?.textContent).toContain('Plain part.');
  });
});

@Component({
  imports: [PageHead],
  template: ` <app-page-head kicker="K" heading="H" lede="L" [stats]="stats" /> `,
})
class HostWithStats {
  protected readonly stats = [
    { label: 'FACILITIES', value: '07' },
    { label: 'SPAN', value: '2017 →' },
  ];
}

describe('PageHead stats', () => {
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HostWithStats],
    }).compileComponents();

    const fixture = TestBed.createComponent(HostWithStats);
    await fixture.whenStable();
    el = fixture.nativeElement as HTMLElement;
  });

  it('renders each pair as a caption over its figure', () => {
    const pairs = [...el.querySelectorAll('.stats .stat')].map((stat) => [
      stat.querySelector('dt')?.textContent?.trim(),
      stat.querySelector('dd')?.textContent?.trim(),
    ]);

    // Paired inside one element rather than compared as two flat lists: that is
    // what proves a figure sits under its own label and not the next one's.
    expect(pairs).toEqual([
      ['FACILITIES', '07'],
      ['SPAN', '2017 →'],
    ]);
  });

  it('keeps the stats inside a description list', () => {
    // A `<dl>` is what says these figures are captioned values rather than a
    // row of unrelated text.
    expect(el.querySelector('.stats')?.tagName.toLowerCase()).toBe('dl');
  });
});
