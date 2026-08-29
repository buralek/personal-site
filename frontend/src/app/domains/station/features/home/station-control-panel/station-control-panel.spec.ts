import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CONTROL_PANELS_URL } from '@station/core/data-access/control-panels/control-panels-api.service';
import { ControlPanelsResponse } from '@station/core/data-access/control-panels/model/control-panel.model';
import { StationControlPanel } from './station-control-panel';

describe('StationControlPanel', () => {
  let component: StationControlPanel;
  let fixture: ComponentFixture<StationControlPanel>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /** Values nothing else in the app knows, so a reading can only be the wire's. */
  const PAYLOAD: ControlPanelsResponse = {
    availability: { level: 'OPEN', percent: 12 },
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

  /** The four instrument frames, in the order the plate lays them out. */
  const LABELS = ['AVAILABILITY', 'STATION STATE', 'COMMITS', 'STACK · LEVELS'];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StationControlPanel],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(StationControlPanel);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /** Answers the panel's one request, then waits for the render it triggers. */
  async function respond(): Promise<void> {
    httpMock.expectOne(CONTROL_PANELS_URL).flush(PAYLOAD);
    await fixture.whenStable();
  }

  async function fail(): Promise<void> {
    httpMock
      .expectOne(CONTROL_PANELS_URL)
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();
  }

  function labels(): string[] {
    const nodes = Array.from(el.querySelectorAll('.inst .label'));
    return nodes.map((label) => label.textContent?.trim() ?? '');
  }

  it('should create', () => {
    httpMock.expectOne(CONTROL_PANELS_URL);
    expect(component).toBeTruthy();
  });

  it('renders the plate head whatever the request is doing', () => {
    httpMock.expectOne(CONTROL_PANELS_URL);

    expect(el.querySelector('.panel-wrap')?.getAttribute('aria-label')).toBe(
      'Station control panel',
    );
    expect(el.querySelector('.panel-head .title')?.textContent).toContain('STATION CONTROL');
    expect(el.querySelector('.panel-head .stamp')?.textContent).toContain('SER. 1991-A');
  });

  it('draws the four instrument frames while the request is still in flight', () => {
    // The frames are furniture: they must be there before the readings are, or
    // the plate changes shape under the reader when the response lands.
    httpMock.expectOne(CONTROL_PANELS_URL);

    expect(labels()).toEqual(LABELS);
    expect(el.querySelector('.panel-lost')).toBeNull();
  });

  it('keeps the frames, their screws and empty bodies once the readings land', async () => {
    await respond();

    expect(labels()).toEqual(LABELS);
    expect(el.querySelectorAll('.inst .screws span').length).toBe(LABELS.length * 2);
    // The instruments themselves arrive one at a time; until then every body
    // is an empty frame.
    Array.from(el.querySelectorAll('.inst .body')).forEach((body) => {
      expect(body.textContent?.trim()).toBe('');
    });
    expect(el.querySelector('.panel-lost')).toBeNull();
  });

  it('reports a lost signal once for the whole panel when the endpoint fails', async () => {
    await fail();

    expect(el.querySelectorAll('.panel-lost').length).toBe(1);
    expect(el.querySelector('.panel-lost')?.textContent).toContain('SIGNAL LOST');
    expect(el.querySelectorAll('.inst').length).toBe(0);
    // The plate stays put — a failed fetch must not collapse the console.
    expect(el.querySelector('.panel-head .title')).toBeTruthy();
  });
});
