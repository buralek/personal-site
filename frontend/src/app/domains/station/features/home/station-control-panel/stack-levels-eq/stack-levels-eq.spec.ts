import { signal, WritableSignal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ControlPanelsApiService } from '@station/core/data-access/control-panels/control-panels-api.service';
import {
  ControlPanelsResponse,
  StackPanel,
} from '@station/core/data-access/control-panels/model/control-panel.model';
import { StackLevelsEq } from './stack-levels-eq';

describe('StackLevelsEq', () => {
  let fixture: ComponentFixture<StackLevelsEq>;
  let el: HTMLElement;
  let panel: WritableSignal<ControlPanelsResponse | undefined>;

  /** Labels and levels nothing else in the app knows, so a bar can only be the wire's. */
  const READING: StackPanel = {
    channels: [
      { label: 'ADA', level: 55 },
      { label: 'COBOL', level: 12 },
      { label: 'APL', level: 87 },
    ],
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
    commit_activity: { total: 21, heatmap: [0.1, 0.5, 1] },
  };

  beforeEach(async () => {
    panel = signal<ControlPanelsResponse | undefined>(undefined);

    await TestBed.configureTestingModule({
      imports: [StackLevelsEq],
      // A stub rather than the real service behind a testing backend: what the
      // equalizer is promised is the signal, and a stub is what lets one
      // fixture walk through several readings — one `httpResource` answers once.
      providers: [
        {
          provide: ControlPanelsApiService,
          useValue: { panel } satisfies Partial<ControlPanelsApiService>,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StackLevelsEq);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  /** Puts one stack reading on the panel the equalizer reads. */
  async function show(stack: StackPanel): Promise<void> {
    panel.set({ stack, ...OTHER_INSTRUMENTS });
    await fixture.whenStable();
  }

  function columns(): HTMLElement[] {
    return Array.from(el.querySelectorAll<HTMLElement>('.v-eqcol'));
  }

  it('raises one bar per channel, to the level the endpoint sent', async () => {
    await show(READING);

    expect(columns().length).toBe(READING.channels.length);
    expect(
      columns().map((column) => column.querySelector<HTMLElement>('.v-bar')?.style.height),
    ).toEqual(['55%', '12%', '87%']);
  });

  it('labels every bar with its channel', async () => {
    await show(READING);

    expect(columns().map((column) => column.querySelector('em')?.textContent?.trim())).toEqual([
      'ADA',
      'COBOL',
      'APL',
    ]);
  });

  it('counts the channels for its header rather than stating a number', async () => {
    // The mock writes `6 CH` beside six hardcoded bars. Counted, the header
    // cannot drift from what is drawn under it.
    await show(READING);

    expect(el.querySelector('.hd b')?.textContent?.trim()).toBe('3 CH');
  });

  it('follows the channels it is given, however many there are', async () => {
    await show(READING);
    await show({ channels: [...READING.channels, { label: 'FORTH', level: 40 }] });

    expect(columns().length).toBe(4);
    expect(el.querySelector('.hd b')?.textContent?.trim()).toBe('4 CH');
  });

  it('prints the fixed caption the mock puts under the bars', async () => {
    await show(READING);

    expect(el.querySelector('.ft')?.textContent).toContain('PROFICIENCY');
    expect(el.querySelector('.ft')?.textContent).not.toContain('SELF-RATED');
  });

  it('prints a lost signal on the screen when it has no reading', () => {
    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(columns().length).toBe(0);
    expect(el.querySelector('.hd')).toBeNull();
    // The controls sit outside the screen and stay put, as on the other two.
    expect(el.querySelectorAll('.controls .knob').length).toBe(2);
  });
});
