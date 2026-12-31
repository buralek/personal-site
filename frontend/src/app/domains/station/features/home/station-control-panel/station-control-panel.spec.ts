import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { CONTROL_PANELS_PATH } from '@station/core/data-access/control-panels/control-panels-api.service';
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
    commit_activity: { total: 21, heatmap: [0.1, 0.5, 1] },
    stack: { channels: [{ label: 'ADA', level: 55 }] },
  };

  /** The four instrument frames, in the order the plate lays them out. */
  const LABELS = ['AVAILABILITY', 'STATION STATE', 'ACTIVITY', 'STACK LEVELS'];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StationControlPanel],
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(StationControlPanel);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /** Answers the panel's one request, then waits for the render it triggers. */
  async function respond(payload: ControlPanelsResponse = PAYLOAD): Promise<void> {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH)).flush(payload);
    await fixture.whenStable();
  }

  async function fail(): Promise<void> {
    httpMock
      .expectOne(testApiUrl(CONTROL_PANELS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();
  }

  function labels(): string[] {
    const nodes = Array.from(el.querySelectorAll('.frame .label'));
    return nodes.map((label) => label.textContent?.trim() ?? '');
  }

  it('should create', () => {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));
    expect(component).toBeTruthy();
  });

  it('renders the plate head whatever the request is doing', () => {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));

    expect(el.querySelector('.panel-wrap')?.getAttribute('aria-label')).toBe(
      'Station control panel',
    );
    expect(el.querySelector('.panel-head .title')?.textContent).toContain('STATION CONTROL');
    expect(el.querySelector('.panel-head .stamp')?.textContent).toContain('SER. 1991-A');
  });

  it('draws the four instrument frames while the request is still in flight', () => {
    // The frames are furniture: they must be there before the readings are, or
    // the plate changes shape under the reader when the response lands.
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));

    expect(labels()).toEqual(LABELS);
  });

  it('keeps the frames and their screws once the readings land', async () => {
    await respond();

    expect(labels()).toEqual(LABELS);
    // Four to a frame, one at each corner.
    expect(el.querySelectorAll('.frame .screws span').length).toBe(LABELS.length * 4);
  });

  it('shows the gauge in the first frame reading the same request', async () => {
    await respond();

    // The plate binds nothing to the gauge — both read the same root service —
    // so this is the assertion that the two are looking at one request. What
    // the gauge draws with it is the gauge's own spec to assert.
    const gauge = el.querySelector('.frame .body app-availability-gauge');

    expect(gauge).toBeTruthy();
    expect(gauge?.textContent).toContain('OPEN · 12%');
  });

  it('mounts its instruments before the readings land', () => {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));

    // An instrument is furniture like the frame around it: it is mounted with
    // nothing to report and decides for itself how to sit empty, so the plate
    // never changes shape when the response arrives.
    expect(el.querySelector('app-availability-gauge')).toBeTruthy();
    expect(el.querySelector('app-station-state-crt')).toBeTruthy();
    expect(el.querySelector('app-commit-activity-heatmap')).toBeTruthy();
    expect(el.querySelector('app-stack-levels-eq')).toBeTruthy();
  });

  it('fills every frame it draws', async () => {
    await respond();

    // The plate is complete: no frame is left as an empty box, which is what
    // would show if an instrument were built and never mounted.
    Array.from(el.querySelectorAll('.frame .body')).forEach((body) => {
      expect(body.childElementCount).toBeGreaterThan(0);
    });
  });

  it('darkens only the GitHub instruments when the backend could not read GitHub', async () => {
    await respond({ ...PAYLOAD, station_state: null, commit_activity: null });

    // The stored instruments keep their readings; only the two that come from
    // GitHub report a lost signal, each in its own frame.
    expect(el.querySelector('app-availability-gauge')?.textContent).toContain('OPEN · 12%');
    expect(el.querySelector('app-stack-levels-eq')?.textContent).toContain('ADA');
    expect(el.querySelector('app-station-state-crt .signal-lost')).toBeTruthy();
    expect(el.querySelector('app-commit-activity-heatmap .signal-lost')).toBeTruthy();
    expect(el.querySelector('app-availability-gauge .signal-lost')).toBeNull();
    expect(el.querySelector('app-stack-levels-eq .signal-lost')).toBeNull();
  });

  it('keeps its whole chassis when the endpoint fails', async () => {
    await fail();

    // A failed fetch must not collapse the console. The plate says nothing
    // about the failure itself: each instrument reports its own, because what
    // an instrument shows with no reading is the instrument's to decide.
    expect(el.querySelector('.panel-head .title')).toBeTruthy();
    expect(labels()).toEqual(LABELS);
    expect(el.querySelector('app-availability-gauge')).toBeTruthy();
  });
});
