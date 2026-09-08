import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageHead } from './page-head';

@Component({
  imports: [PageHead],
  template: `
    <app-page-head kicker="SECTION 04 · OPEN FREQUENCY" heading="TRANSMISSION" [lede]="lede">
      <img headArt class="art" src="comet.svg" alt="" />
    </app-page-head>
  `,
})
class HostWithoutEmphasis {
  protected readonly lede = 'The station is listening.';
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

  it('renders no stats and no sky graphic', () => {
    // Both are styled in the design mock and drawn nowhere in it. This is the
    // guard against someone reconstructing a section out of leftover CSS.
    expect(el.querySelector('dl.stats')).toBeNull();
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
