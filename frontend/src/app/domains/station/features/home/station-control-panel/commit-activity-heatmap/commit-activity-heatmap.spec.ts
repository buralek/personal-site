import { signal, WritableSignal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';
import {
  CommitActivityPanel,
  ControlPanelsResponse,
} from '@station/core/data-access/control-panels/model/control-panel.model';
import { CommitActivityHeatmap } from './commit-activity-heatmap';

describe('CommitActivityHeatmap', () => {
  let fixture: ComponentFixture<CommitActivityHeatmap>;
  let el: HTMLElement;
  let panel: WritableSignal<ControlPanelsResponse | undefined>;

  /** Two weeks of cells, so a column count has something to be wrong about. */
  const READING: CommitActivityPanel = {
    total: 1284,
    heatmap: [0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1, 0.15, 0.25, 0.35, 0.45],
  };

  /** The three readings this instrument never looks at. */
  const OTHER_INSTRUMENTS = {
    availability: { level: 'OPEN' as const, percent: 12 },
    station_state: {
      project: 'signal-box/v9',
      branch: 'feat/levers',
      commits_this_week: 3,
      tests_passing: 7,
      tests_total: 9,
      status: 'idling',
    },
    stack: { channels: [{ label: 'ADA', level: 55 }] },
  };

  beforeEach(async () => {
    // The window is named from today back across the cells, so the clock is an
    // input to this component and is pinned like any other. Only `Date` is
    // faked — faking timers as well would leave `whenStable` waiting forever.
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date('2026-08-30T12:00:00Z'));

    panel = signal<ControlPanelsResponse | undefined>(undefined);

    await TestBed.configureTestingModule({
      imports: [CommitActivityHeatmap],
      // A stub rather than the real service behind a testing backend: what the
      // grid is promised is the signal, and a stub is what lets one fixture
      // walk through several readings — one `httpResource` answers once.
      providers: [
        {
          provide: ControlPanelsApiService,
          useValue: { panel } satisfies Partial<ControlPanelsApiService>,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CommitActivityHeatmap);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  /** Puts one commit-activity reading on the panel the grid reads. */
  async function show(activity: CommitActivityPanel): Promise<void> {
    panel.set({ commit_activity: activity, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();
  }

  function cells(): HTMLElement[] {
    return Array.from(el.querySelectorAll<HTMLElement>('.v-heat i'));
  }

  function columns(): string {
    return el.querySelector<HTMLElement>('.v-heat')?.style.getPropertyValue('--heat-columns') ?? '';
  }

  it('draws one cell per entry, at the intensity the endpoint sent', async () => {
    await show(READING);

    expect(cells().length).toBe(READING.heatmap.length);
    expect(cells().map((cell) => Number.parseFloat(cell.style.opacity))).toEqual(READING.heatmap);
  });

  it('wraps the grid to seven rows by counting the cells it was given', async () => {
    // Fourteen cells over seven days is two weeks wide. Derived, never fixed at
    // the mock's thirteen — the payload decides how much history it sends.
    await show(READING);

    expect(columns()).toBe('2');
  });

  it('reshapes rather than breaking when the history is shortened', async () => {
    await show({ ...READING, heatmap: READING.heatmap.slice(0, 7) });

    expect(cells().length).toBe(7);
    expect(columns()).toBe('1');
  });

  it('never lets the grid collapse to no columns at all', async () => {
    await show({ ...READING, heatmap: [] });

    expect(cells().length).toBe(0);
    expect(columns()).toBe('1');
  });

  it('prints the totals around the grid from the reading', async () => {
    await show(READING);

    // Grouped for reading, which is a rendering decision and stays here rather
    // than arriving pre-formatted from the wire.
    expect(el.querySelector('.hd b')?.textContent).toContain('1,284');
  });

  it('names the window in months, counted back from today across the cells', async () => {
    // Ninety-one cells ending 30 Aug 2026 reach back into June.
    await show({ ...READING, heatmap: Array.from({ length: 91 }, () => 0.5) });

    expect(el.querySelector('.hd')?.textContent).toContain('CONTRIB JUN - AUG');
  });

  it('names one month when the history does not reach into another', async () => {
    await show({ ...READING, heatmap: Array.from({ length: 14 }, () => 0.5) });

    expect(el.querySelector('.hd')?.textContent).toContain('CONTRIB AUG');
  });

  it('never names the window in weeks, which the grid would contradict', async () => {
    await show(READING);

    // The payload carries no window of its own, and one stated here in weeks
    // could disagree with the grid drawn beneath it — which is the design's
    // own bug, a 52W header over eighteen columns.
    expect(el.querySelector('.hd')?.textContent).not.toMatch(/\d+\s*W\b/);
  });

  it('reports no streak, which the console no longer shows', async () => {
    await show(READING);

    expect(el.textContent).not.toContain('STREAK');
  });

  it('wears the same controls row as the readout beside it', async () => {
    await show(READING);

    // Not decoration for its own sake: the row is what makes the two consoles
    // the same height inside their frames.
    expect(el.querySelectorAll('.controls .knob').length).toBe(2);
    expect(el.querySelector('.controls .btn-led')?.textContent?.trim()).toBe('SYNC');
  });

  it('carries a fixed legend that reads nothing from the panel', async () => {
    await show(READING);

    expect(el.querySelectorAll('.legend i').length).toBe(4);
    expect(el.querySelector('.legend')?.textContent).toContain('LESS');
    expect(el.querySelector('.legend')?.textContent).toContain('MORE');
  });

  it('prints a lost signal when the panel arrived without commit activity', async () => {
    // The backend could not read GitHub: the panel came, this reading did not.
    panel.set({ commit_activity: null, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();

    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(cells().length).toBe(0);
    expect(el.querySelector('.hd')).toBeNull();
  });

  it('prints a lost signal on the screen when it has no reading', () => {
    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(cells().length).toBe(0);
    expect(el.querySelector('.hd')).toBeNull();
    // The controls sit outside the screen and stay put, as on the readout.
    expect(el.querySelectorAll('.controls .knob').length).toBe(2);
  });
});
