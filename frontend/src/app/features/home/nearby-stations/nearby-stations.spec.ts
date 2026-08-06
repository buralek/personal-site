import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NearbyStations } from './nearby-stations';

describe('NearbyStations', () => {
  let component: NearbyStations;
  let fixture: ComponentFixture<NearbyStations>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NearbyStations],
    }).compileComponents();

    fixture = TestBed.createComponent(NearbyStations);
    component = fixture.componentInstance;
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the frame with its four corner brackets', () => {
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
    expect(el.querySelector('.slot-tag')?.textContent).toContain('NEARBY STATIONS');
  });

  it('links out to every contact channel', () => {
    const links: HTMLAnchorElement[] = Array.from(el.querySelectorAll('.slot-contacts a'));
    expect(links.map((a) => a.getAttribute('href'))).toEqual([
      'mailto:buralek91@gmail.com',
      'https://github.com/buralek',
      'https://linkedin.com/in/aleksandr-burashnikov',
    ]);
  });

  it('shows the mail address with its @ intact', () => {
    // &#64; in the template is an escape for Angular's block parser, not
    // something the reader should ever see.
    const mail = el.querySelector('.slot-contacts a');
    expect(mail?.textContent?.trim()).toBe('buralek91@gmail.com');
  });

  it('opens external profiles safely in a new tab', () => {
    const external: HTMLAnchorElement[] = Array.from(
      el.querySelectorAll('.slot-contacts a[target="_blank"]'),
    );
    expect(external.length).toBe(2);
    for (const link of external) {
      expect(link.getAttribute('rel')).toContain('noopener');
    }
  });
});
