import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { CVS_PATH, CvsApiService } from './cvs-api.service';

describe('CvsApiService', () => {
  let service: CvsApiService;
  let httpMock: HttpTestingController;
  let appRef: ApplicationRef;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(CvsApiService);
    httpMock = TestBed.inject(HttpTestingController);
    appRef = TestBed.inject(ApplicationRef);

    // The resource fetches from an effect, so nothing is in flight until the
    // effects are flushed.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('asks with HEAD, so the file itself is never fetched', () => {
    const request = httpMock.expectOne(testApiUrl(CVS_PATH));

    expect(request.request.method).toBe('HEAD');
  });

  it('exposes the absolute URL of the file', () => {
    httpMock.expectOne(testApiUrl(CVS_PATH));

    expect(service.downloadUrl).toBe(testApiUrl(CVS_PATH));
  });

  it('reports no CV before the answer lands', () => {
    httpMock.expectOne(testApiUrl(CVS_PATH));

    expect(service.exists()).toBe(false);
  });

  it('reports a CV once the backend answers 200', async () => {
    httpMock.expectOne(testApiUrl(CVS_PATH)).flush(null);
    await appRef.whenStable();

    expect(service.exists()).toBe(true);
  });

  it('reports no CV when the backend answers 404', async () => {
    httpMock.expectOne(testApiUrl(CVS_PATH)).flush(null, { status: 404, statusText: 'Not Found' });
    await appRef.whenStable();

    expect(service.exists()).toBe(false);
  });
});
