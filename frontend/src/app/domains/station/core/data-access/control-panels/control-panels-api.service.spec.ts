import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { CONTROL_PANELS_PATH, ControlPanelsApiService } from './control-panels-api.service';
import { ControlPanelsResponse } from './model/control-panel.model';

describe('ControlPanelsApiService', () => {
  let service: ControlPanelsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  /**
   * A payload with values nothing else in the app knows about: whatever comes
   * back out of the service can then only have come from the wire.
   */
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

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ControlPanelsApiService);
    httpMock = TestBed.inject(HttpTestingController);
    appRef = TestBed.inject(ApplicationRef);

    // The resource fetches from an effect, so nothing is in flight until the
    // effects are flushed.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('requests the control panels resource at its absolute URL', () => {
    // The constant, never a retyped literal — the assertion follows the host.
    const request = httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));

    expect(request.request.method).toBe('GET');
  });

  it('has no panel before the response lands', () => {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH));

    // Undefined rather than a stand-in object: invented numbers would render
    // as though they were measurements.
    expect(service.panel()).toBeUndefined();
  });

  it('exposes the panel the endpoint answered with', async () => {
    httpMock.expectOne(testApiUrl(CONTROL_PANELS_PATH)).flush(PAYLOAD);
    await appRef.whenStable();

    expect(service.panel()).toEqual(PAYLOAD);
  });

  it('reports the failure and keeps the panel undefined when the endpoint is down', async () => {
    httpMock
      .expectOne(testApiUrl(CONTROL_PANELS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await appRef.whenStable();

    expect(service.resource.error()).toBeDefined();
    expect(service.panel()).toBeUndefined();
  });
});
