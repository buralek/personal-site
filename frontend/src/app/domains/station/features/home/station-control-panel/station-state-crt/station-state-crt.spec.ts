import { signal, WritableSignal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';
import {
  ControlPanelsResponse,
  StationStatePanel,
} from '@station/core/data-access/control-panels/model/control-panel.model';
import { StationStateCrt } from './station-state-crt';

describe('StationStateCrt', () => {
  let fixture: ComponentFixture<StationStateCrt>;
  let el: HTMLElement;
  let panel: WritableSignal<ControlPanelsResponse | undefined>;

  /** Values nothing else in the app knows, so a line can only be the wire's. */
  const READING: StationStatePanel = {
    project: 'signal-box/v9',
    branch: 'feat/levers',
    commits_this_week: 3,
    tests_passing: 7,
    tests_total: 9,
    status: 'idling',
  };

  /** The three readings this instrument never looks at. */
  const OTHER_INSTRUMENTS = {
    availability: { level: 'OPEN' as const, percent: 12 },
    commit_activity: { total: 21, heatmap: [0.1, 0.5, 1] },
    stack: { channels: [{ label: 'ADA', level: 55 }] },
  };

  beforeEach(async () => {
    panel = signal<ControlPanelsResponse | undefined>(undefined);

    await TestBed.configureTestingModule({
      imports: [StationStateCrt],
      // A stub rather than the real service behind a testing backend: what the
      // screen is promised is the signal, and a stub is what lets one fixture
      // walk through several readings — one `httpResource` answers once.
      providers: [
        {
          provide: ControlPanelsApiService,
          useValue: { panel } satisfies Partial<ControlPanelsApiService>,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StationStateCrt);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  /** Puts one station-state reading on the panel the screen reads. */
  async function show(state: StationStatePanel): Promise<void> {
    panel.set({ station_state: state, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();
  }

  function textsOf(selector: string): string[] {
    const nodes = Array.from(el.querySelectorAll(selector));
    return nodes.map((node) => node.textContent?.trim() ?? '');
  }

  it('prints every field the station reports, each on its keys line', async () => {
    await show(READING);

    expect(textsOf('.k')).toEqual(['project', 'branch', 'commits', 'tests', 'status']);
    expect(textsOf('.v')).toEqual([
      'signal-box/v9',
      'feat/levers',
      '+3 this week',
      'passing 7/9',
      'idling_',
    ]);
  });

  it('composes the tests line from both numbers rather than one served string', async () => {
    await show({ ...READING, tests_passing: 41, tests_total: 128 });

    expect(textsOf('.v')).toContain('passing 41/128');
  });

  it('prints no data on the tests line when the build has no test report', async () => {
    await show({ ...READING, tests_passing: null, tests_total: null });

    expect(textsOf('.k')).toContain('tests');
    expect(textsOf('.v')).toContain('no data');
    expect(textsOf('.v').some((text) => text.startsWith('passing'))).toBe(false);
  });

  it('prints no data when only one count is missing, never half a fraction', async () => {
    await show({ ...READING, tests_passing: 7, tests_total: null });

    expect(textsOf('.v')).toContain('no data');
    expect(textsOf('.v').some((text) => text.startsWith('passing'))).toBe(false);
  });

  it('follows the reading rather than holding anything of its own', async () => {
    await show(READING);
    await show({ ...READING, branch: 'main', status: 'idle' });

    expect(textsOf('.v')).toContain('main');
    expect(textsOf('.v')).not.toContain('feat/levers');
  });

  it('carries a cursor that blinks on its own, with nothing bound to it', async () => {
    await show(READING);
    const cursor = el.querySelector('.blink');

    expect(cursor).toBeTruthy();
    expect(cursor?.textContent).toBe('_');
  });

  it('prints a lost signal on the screen when it has no reading', () => {
    // The screen reports its own silence rather than being taken down: an
    // unlit CRT and a broken one look the same.
    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(textsOf('.k')).toEqual([]);
    expect(el.querySelector('.blink')).toBeNull();
  });

  it('prints a lost signal when the panel arrived without a station state', async () => {
    // The backend could not read GitHub: the panel came, this reading did not.
    panel.set({ station_state: null, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();

    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(textsOf('.k')).toEqual([]);
  });

  it('keeps its screen and its controls whatever it has to report', async () => {
    expect(el.querySelector('.screen')).toBeTruthy();
    expect(el.querySelectorAll('.controls .knob').length).toBe(2);
    expect(textsOf('.btn-led')).toEqual(['TUNE', 'SYNC']);

    await show(READING);

    expect(el.querySelector('.screen')).toBeTruthy();
    expect(el.querySelectorAll('.controls .knob').length).toBe(2);
  });
});
