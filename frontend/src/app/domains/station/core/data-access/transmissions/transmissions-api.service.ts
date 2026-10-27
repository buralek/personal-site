import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { injectApiUrl } from '@app/core/config/app-config';
import { TransmissionRequest } from './model/transmission.model';

/** Single place the path is spelled, so the mock responder can't drift from it. */
export const TRANSMISSIONS_PATH = '/transmissions';

/**
 * Sends a message from the contacts console to the station.
 *
 * A method rather than an `httpResource`, unlike every other client here. A
 * resource models state the app keeps in sync with a server and re-reads on
 * demand; a transmission is a one-shot command the reader triggers, has no
 * value to re-read, and must never be replayed by a refresh. The component
 * owns the state around the call, because idle/sending/sent/failed is a fact
 * about the form rather than about the station.
 */
@Service()
export class TransmissionsApiService {
  private readonly http = inject(HttpClient);
  private readonly url = injectApiUrl(TRANSMISSIONS_PATH);

  /**
   * Resolves when the station has accepted the message for delivery — `202`,
   * with no body to read. It is never readable afterwards, which is why
   * nothing here returns an id.
   */
  send(request: TransmissionRequest): Observable<void> {
    return this.http.post<void>(this.url, request);
  }
}
