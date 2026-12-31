import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { TransmissionRequest } from './model/transmission.model';
import { TRANSMISSIONS_PATH, TransmissionsApiService } from './transmissions-api.service';

describe('TransmissionsApiService', () => {
  let service: TransmissionsApiService;
  let httpMock: HttpTestingController;

  const REQUEST: TransmissionRequest = {
    reply_to: 'someone@example.test',
    subject: 'A contracting question',
    body: 'Could we set up a call next week?',
    copy_to_sender: false,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(TransmissionsApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('posts nothing until asked', () => {
    // Unlike the resources here, sending is a command: it must never fire
    // from being injected, or a page view would send a message.
    httpMock.expectNone(testApiUrl(TRANSMISSIONS_PATH));
    expect(service).toBeTruthy();
  });

  it('posts the transmission to its absolute URL', () => {
    service.send(REQUEST).subscribe();

    // The constant, never a retyped literal — the assertion follows the host.
    const request = httpMock.expectOne(testApiUrl(TRANSMISSIONS_PATH));
    expect(request.request.method).toBe('POST');
  });

  it('sends the payload with the wire spelling of every field', () => {
    service.send(REQUEST).subscribe();

    const { request } = httpMock.expectOne(testApiUrl(TRANSMISSIONS_PATH));
    const body = request.body as Record<string, unknown>;

    // snake_case on the wire, whatever the component called them.
    // The whole payload, pinned: a field added here is a change to a contract
    // the backend has to agree to, not a detail of this component.
    expect(Object.keys(body).sort()).toEqual(['body', 'copy_to_sender', 'reply_to', 'subject']);
    expect(body['reply_to']).toBe('someone@example.test');
  });

  it('names no destination, so the endpoint cannot be aimed', () => {
    service.send(REQUEST).subscribe();

    const { request } = httpMock.expectOne(testApiUrl(TRANSMISSIONS_PATH));
    const body = request.body as Record<string, unknown>;

    // The server holds the one address it delivers to. A recipient field here
    // would make this an open relay however the backend validated it.
    expect(body['to']).toBeUndefined();
    expect(body['recipient']).toBeUndefined();
  });

  it('completes on the 202 the station answers with, reading no body', () => {
    let completed = false;
    service.send(REQUEST).subscribe({ complete: () => (completed = true) });

    httpMock
      .expectOne(testApiUrl(TRANSMISSIONS_PATH))
      .flush(null, { status: 202, statusText: 'Accepted' });

    expect(completed).toBe(true);
  });
});
