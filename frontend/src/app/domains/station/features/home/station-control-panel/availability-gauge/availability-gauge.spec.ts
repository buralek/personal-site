import { signal, WritableSignal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';
import {
  AvailabilityLevel,
  ControlPanelsResponse,
} from '@station/core/data-access/control-panels/model/control-panel.model';
import { AvailabilityGauge } from './availability-gauge';

describe('AvailabilityGauge', () => {
  let fixture: ComponentFixture<AvailabilityGauge>;
  let el: HTMLElement;
  let panel: WritableSignal<ControlPanelsResponse | undefined>;

  /** The three readings this instrument never looks at, so one can vary alone. */
  const OTHER_INSTRUMENTS = {
    station_state: {
      project: 'signal-box/v9',
      branch: 'feat/levers',
      commits_this_week: 3,
      tests_passing: 7,
      tests_total: 9,
      status: 'idling',
    },
    commit_activity: { weeks: 4, total: 21, streak_days: 2, heatmap: [0.1, 0.5, 1] },
    stack: { channels: [{ label: 'ADA', level: 55 }] },
  };

  beforeEach(async () => {
    panel = signal<ControlPanelsResponse | undefined>(undefined);

    await TestBed.configureTestingModule({
      imports: [AvailabilityGauge],
      // A stub rather than the real service behind a testing backend: what the
      // gauge is promised is the signal, and a stub is what lets one fixture
      // walk through several readings — one `httpResource` answers once.
      providers: [
        {
          provide: ControlPanelsApiService,
          useValue: { panel } satisfies Partial<ControlPanelsApiService>,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AvailabilityGauge);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  /** Puts one availability reading on the panel the gauge reads. */
  async function show(level: AvailabilityLevel, percent: number): Promise<void> {
    panel.set({ availability: { level, percent }, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();
  }

  /** The panel before its request lands: nothing to report yet. */
  async function showNothing(): Promise<void> {
    panel.set(undefined);
    await fixture.whenStable();
  }

  function needleRotation(): string {
    return el.querySelector<HTMLElement>('.needle')?.style.transform ?? '';
  }

  function needleAngle(): number {
    return Number.parseFloat(needleRotation().replace('rotate(', ''));
  }

  function reading(): string {
    return el.querySelector('.reading')?.textContent?.trim() ?? '';
  }

  it('points the needle hard left at nothing booked', async () => {
    await show('OPEN', 0);

    expect(needleAngle()).toBeCloseTo(-90, 5);
  });

  it('points the needle straight up at the halfway reading', async () => {
    await show('SOON', 50);

    expect(needleAngle()).toBeCloseTo(0, 5);
  });

  it('points the needle hard right at fully booked', async () => {
    await show('BUSY', 100);

    expect(needleAngle()).toBeCloseTo(90, 5);
  });

  it('sweeps the needle in proportion to the reading', async () => {
    // 80% of a 180° sweep, measured from the left end: the dial's own arc runs
    // exactly half a circle, so a percentage maps to 1.8° of it.
    await show('BUSY', 80);

    expect(needleAngle()).toBeCloseTo(54, 5);
    expect(needleRotation()).toBe('rotate(54deg)');
  });

  it('keeps the needle on the dial when the reading runs past its ends', async () => {
    await show('BUSY', 140);
    expect(needleAngle()).toBeCloseTo(90, 5);

    await show('OPEN', -20);
    expect(needleAngle()).toBeCloseTo(-90, 5);
  });

  it('never renders a fixed needle angle of its own', async () => {
    // The mock's needle is a hardcoded `rotate(58 100 110)`. Two different
    // readings producing two different angles is what proves it was replaced.
    await show('OPEN', 10);
    const open = needleRotation();

    await show('BUSY', 90);
    const busy = needleRotation();

    expect(open).not.toBe(busy);
    expect(open).not.toContain('58');
    expect(busy).not.toContain('58');
  });

  it('reports a lost signal instead of a dial when it has no reading', () => {
    // A dial with no needle would still claim a working instrument, so the
    // whole thing goes rather than any part of it being drawn empty.
    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(el.querySelector('.dial')).toBeNull();
    expect(el.querySelector('.reading')).toBeNull();
  });

  it('takes the dial down again when a reading is withdrawn', async () => {
    await show('BUSY', 80);
    expect(el.querySelector('.dial')).toBeTruthy();
    expect(el.querySelector('.signal-lost')).toBeNull();

    await showNothing();
    expect(el.querySelector('.dial')).toBeNull();
    expect(el.querySelector('.signal-lost')).toBeTruthy();
  });

  it('reads out each level the endpoint can report', async () => {
    await show('OPEN', 12);
    expect(reading()).toBe('OPEN · 12%');

    await show('SOON', 55);
    expect(reading()).toBe('SOON · 55%');

    await show('BUSY', 80);
    expect(reading()).toBe('BUSY · 80%');
  });
});
