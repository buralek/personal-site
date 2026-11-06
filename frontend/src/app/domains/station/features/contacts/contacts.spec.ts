import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig } from '@app/core/config/testing/provide-test-app-config';
import { Contacts } from './contacts';

describe('Contacts', () => {
  let component: Contacts;
  let fixture: ComponentFixture<Contacts>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Contacts],
      // The channel patch fetches its contacts; this spec never answers that
      // request, since what the patch renders is its own spec's business.
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Contacts);
    component = fixture.componentInstance;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
    el = fixture.nativeElement as HTMLElement;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('opens with the page head, naming the section and the transmission', () => {
    // What the band itself renders is PageHead's own spec to assert; what
    // matters here is that this page mounts one and tells it what to say.
    expect(el.querySelector('app-page-head')).toBeTruthy();
    expect(el.querySelector('.kicker')?.textContent).toContain('SECTION 04');
    expect(el.querySelector('h1')?.textContent).toContain('TRANSMISSION');
  });

  it('flies its comet over the head as referenced artwork', () => {
    const comet = el.querySelector<HTMLImageElement>('.head-comet');

    expect(comet).toBeTruthy();
    // Decorative — it says nothing the band's own words don't.
    expect(comet?.getAttribute('alt')).toBe('');
    // An <img> pointed at a file, never inline <svg> markup.
    expect(el.querySelector('.page-head svg')).toBeNull();
  });

  it('carries the status strip between the head and the console', () => {
    const children = Array.from(el.children);
    const strip = el.querySelector('app-status-strip')!;
    const head = el.querySelector('app-page-head')!;
    const console = el.querySelector('section.panel-wrap')!;

    expect(children.indexOf(strip)).toBeGreaterThan(children.indexOf(head));
    expect(children.indexOf(console)).toBeGreaterThan(children.indexOf(strip));
  });

  it('draws the console plate and its head before anything fills it', () => {
    // The plate is fixed furniture: it must be the size it will be once the
    // composer and the patch arrive, so the page does not reflow under a
    // reader when they do.
    expect(el.querySelector('.panel-head .title')?.textContent).toContain('TRANSMISSION CONSOLE');
    expect(el.querySelector('.panel-head .live')?.textContent).toContain('SIGNAL LIVE');
    expect(el.querySelector('.panel-head .stamp')?.textContent).toContain('SER. 1740-C');
    expect(el.querySelector('.tc-grid')).toBeTruthy();
  });

  it('mounts the composer and the patch in the console, in that order', () => {
    // What each draws is its own spec's business; what matters here is that
    // the page puts both on the plate, composer first as the design lays it out.
    const columns = Array.from(el.querySelectorAll('.tc-grid > *')).map((c) => c.tagName);

    expect(columns).toEqual(['APP-TRANSMISSION-COMPOSER', 'APP-CHANNEL-PATCH']);
  });

  it('closes the console with the routing strip, below both columns', () => {
    const onThePlate = Array.from(el.querySelector('section.panel-wrap')!.children);
    const routing = el.querySelector('app-signal-routing')!;
    const grid = el.querySelector('.tc-grid')!;

    // Both have to be on the plate before their order means anything —
    // `indexOf` answers -1 for something that isn't, which would let a strip
    // that escaped the plate pass a comparison against it.
    expect(onThePlate).toContain(routing);
    expect(onThePlate).toContain(grid);
    // Inside the plate, not after it: the strip explains the console above it
    // and reads as part of the same instrument.
    expect(onThePlate.indexOf(routing)).toBeGreaterThan(onThePlate.indexOf(grid));
  });
});
