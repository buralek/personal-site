import { ComponentFixture, TestBed } from '@angular/core/testing';

import { STATION_READINGS, StatusStrip } from './status-strip';

describe('StatusStrip', () => {
  let fixture: ComponentFixture<StatusStrip>;
  let el: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StatusStrip],
    }).compileComponents();

    fixture = TestBed.createComponent(StatusStrip);
    fixture.componentRef.setInput('pip', 'SIGNAL LIVE · ALL SYSTEMS GO');
    await fixture.whenStable();
    el = fixture.nativeElement as HTMLElement;
  });

  it('should create', () => {
    expect(el.querySelector('section.strip')).toBeTruthy();
  });

  it('renders the pip it was given', () => {
    expect(el.querySelector('.pip')?.textContent).toContain('SIGNAL LIVE');
  });

  it('omits the centre motto and the readings group when it has neither', () => {
    expect(el.querySelector('.center')).toBeNull();
    // An empty `.right` would still spend its flex gap against the pip.
    expect(el.querySelector('.right')).toBeNull();
  });

  it('renders the centre motto when given one', async () => {
    fixture.componentRef.setInput('center', 'TYPE · TUNE · TRANSMIT');
    await fixture.whenStable();

    expect(el.querySelector('.center')?.textContent).toContain('TYPE · TUNE · TRANSMIT');
  });

  it('renders the station readings every page shares', async () => {
    // Both pages pass this same constant, so what it renders is asserted once
    // here rather than in each page's spec.
    fixture.componentRef.setInput('readings', STATION_READINGS);
    await fixture.whenStable();

    const text = el.querySelector('.right')?.textContent ?? '';
    expect(text).toContain('52.387');
    expect(text).toContain('LOCAL');
    expect(el.querySelector('.right b')?.textContent).toBe('14:22');
  });

  it('renders one entry per reading, emphasising only the value', async () => {
    fixture.componentRef.setInput('readings', [
      { label: '52.387° N - 4.646° E' },
      { label: 'LOCAL', value: '14:22', suffix: 'UTC+1' },
    ]);
    await fixture.whenStable();

    const readings = Array.from(el.querySelectorAll('.reading'));
    expect(readings.length).toBe(2);

    // A reading with no value carries no <b> at all, rather than an empty one.
    expect(readings[0].querySelector('b')).toBeNull();
    expect(readings[0].textContent).toContain('52.387');

    expect(readings[1].querySelector('b')?.textContent).toBe('14:22');
    expect(readings[1].textContent).toContain('LOCAL');
    expect(readings[1].textContent).toContain('UTC+1');
  });
});
