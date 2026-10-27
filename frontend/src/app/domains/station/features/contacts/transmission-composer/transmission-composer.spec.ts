import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatTooltip } from '@angular/material/tooltip';
import { By } from '@angular/platform-browser';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { TRANSMISSIONS_PATH } from '@station/core/data-access/transmissions/transmissions-api.service';
import { TransmissionComposer } from './transmission-composer';

describe('TransmissionComposer', () => {
  let fixture: ComponentFixture<TransmissionComposer>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransmissionComposer],
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TransmissionComposer);
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  function field<T extends HTMLElement>(selector: string): T {
    return el.querySelector<T>(selector)!;
  }

  function sendButton(): HTMLButtonElement {
    return field<HTMLButtonElement>('button[type="submit"]');
  }

  /**
   * The key refuses via ARIA rather than the `disabled` attribute, so it keeps
   * its tab stop and its tooltip. `disabled` would report `false` here whether
   * or not the guard works, which is why nothing asserts on it.
   */
  function refuses(): boolean {
    return sendButton().getAttribute('aria-disabled') === 'true';
  }

  /**
   * The send key's `MatTooltip`, read as a directive rather than through the
   * overlay it renders into: the overlay is a sibling of the fixture, and
   * nothing about hover timing is this component's to assert.
   */
  function tip(): MatTooltip | null {
    return fixture.debugElement.query(By.directive(MatTooltip))?.injector.get(MatTooltip) ?? null;
  }

  /** Types into a field the way a reader would, then lets the view settle. */
  async function type(selector: string, value: string): Promise<void> {
    const input = field<HTMLInputElement | HTMLTextAreaElement>(selector);
    input.value = value;
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }

  async function fillIn(): Promise<void> {
    await type('#reply-to', 'someone@example.test');
    await type('#subject', 'A contracting question');
    await type('#body', 'Could we set up a call next week?');
  }

  it('should create', () => {
    expect(el.querySelector('form')).toBeTruthy();
  });

  it('labels every field a reader can reach', () => {
    // A placeholder is not a label: it disappears the moment you type.
    for (const id of ['reply-to', 'subject', 'body']) {
      expect(el.querySelector(`label[for="${id}"]`)).toBeTruthy();
    }
    expect(el.querySelector('.tc-check')?.textContent).toContain('SEND ME A COPY');
  });

  it('will not send until every field is filled', async () => {
    expect(refuses()).toBe(true);

    await type('#reply-to', 'someone@example.test');
    await type('#subject', 'A contracting question');
    expect(refuses()).toBe(true);

    await type('#body', 'Could we set up a call next week?');
    expect(refuses()).toBe(false);
  });

  it('treats whitespace as empty', async () => {
    await fillIn();
    await type('#subject', '   ');

    expect(refuses()).toBe(true);
  });

  it('posts nothing when the key is pressed while it is refusing', async () => {
    // The guard is in the handler, not in a `disabled` attribute, so this is
    // the assertion that actually holds the line.
    await type('#reply-to', 'someone@example.test');
    sendButton().click();
    await fixture.whenStable();

    httpMock.expectNone(testApiUrl(TRANSMISSIONS_PATH));
  });

  it('says which fields it is still waiting for', async () => {
    expect(tip()?.message).toBe(
      'Needs a return address, a subject, and a message before it can transmit.',
    );

    await type('#reply-to', 'someone@example.test');
    expect(tip()?.message).toBe('Needs a subject and a message before it can transmit.');

    await type('#subject', 'A contracting question');
    expect(tip()?.message).toBe('Needs a message before it can transmit.');
  });

  it('drops the tooltip once it will send', async () => {
    await fillIn();

    // A tooltip on a key that works is noise under every hover, and an empty
    // message is how MatTooltip is told to show nothing.
    expect(tip()?.message).toBe('');
  });

  it('dresses the tooltip in the station palette', () => {
    // The class carries the palette and lifts the 200px cap that would fold
    // one sentence into five lines; both are set in global styles, which no
    // component stylesheet can reach.
    expect(tip()?.tooltipClass).toBe('screen-tip');
    expect(tip()?.position).toBe('above');
  });

  it('prints the subject on the screen as it is typed', async () => {
    await type('#subject', 'A contracting question');

    expect(field('.tc-crt').textContent).toContain('A contracting question');
  });

  it('names the station on the screen, never an address', () => {
    // The composer spells no destination: the server holds the one address it
    // delivers to, and this repo is public.
    expect(field('.tc-crt').textContent).not.toContain('@');
  });

  it('sends what was typed, trimmed, with the copy box as the reader left it', async () => {
    await fillIn();
    await type('#body', '  Could we set up a call next week?  ');
    field<HTMLInputElement>('.tc-check input').click();
    await fixture.whenStable();

    sendButton().click();
    await fixture.whenStable();

    const { request } = httpMock.expectOne(testApiUrl(TRANSMISSIONS_PATH));
    const body = request.body as Record<string, unknown>;
    expect(body['reply_to']).toBe('someone@example.test');
    expect(body['body']).toBe('Could we set up a call next week?');
    // Ticked by default, so one click turns it off.
    expect(body['copy_to_sender']).toBe(false);
  });

  it('says it is sending, and cannot be sent twice', async () => {
    await fillIn();
    sendButton().click();
    await fixture.whenStable();

    expect(sendButton().textContent).toContain('SENDING');
    expect(refuses()).toBe(true);
    expect(tip()?.message).toContain('wait for the station');

    httpMock
      .expectOne(testApiUrl(TRANSMISSIONS_PATH))
      .flush(null, { status: 202, statusText: 'Accepted' });
  });

  it('replaces the form with a confirmation once the station accepts', async () => {
    await fillIn();
    sendButton().click();
    await fixture.whenStable();
    httpMock
      .expectOne(testApiUrl(TRANSMISSIONS_PATH))
      .flush(null, { status: 202, statusText: 'Accepted' });
    await fixture.whenStable();

    expect(el.querySelector('.tc-done')?.textContent).toContain('ACCEPTED');
    // The filled form is gone, so the same message cannot be sent again.
    expect(el.querySelector('#body')).toBeNull();
  });

  it('reports a failure in words, and keeps what was typed', async () => {
    await fillIn();
    sendButton().click();
    await fixture.whenStable();
    httpMock.expectOne(testApiUrl(TRANSMISSIONS_PATH)).flush(
      { detail: 'Too many transmissions. Try again in an hour.' },
      {
        status: 429,
        statusText: 'Too Many Requests',
      },
    );
    await fixture.whenStable();

    const failed = field('.tc-failed');
    // Announced, not merely coloured.
    expect(failed.getAttribute('role')).toBe('alert');
    // The station's own words, which explain what this component cannot know.
    expect(failed.textContent).toContain('Try again in an hour');
    // Nothing typed is lost — the reader can send it again.
    expect(field<HTMLTextAreaElement>('#body').value).toContain('call next week');
    expect(refuses()).toBe(false);
  });

  it('falls back to the status when the failure carries no words', async () => {
    await fillIn();
    sendButton().click();
    await fixture.whenStable();
    httpMock
      .expectOne(testApiUrl(TRANSMISSIONS_PATH))
      .flush(null, { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    expect(field('.tc-failed').textContent).toContain('500');
  });

  it('shows no draft indicator, because nothing is stored', () => {
    // The design draws "DRAFT SAVED · 14:22"; the page keeps no draft, and an
    // indicator saying otherwise would be a claim it cannot keep.
    expect(el.textContent).not.toContain('DRAFT SAVED');
  });
});
