import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal, WritableSignal } from '@angular/core';
import { MatTooltipModule } from '@angular/material/tooltip';

import { TransmissionsApiService } from '@station/core/data-access/transmissions/transmissions-api.service';

/** Where the form is in its one-shot lifecycle. */
type ComposerState = 'idle' | 'sending' | 'sent' | 'failed';

/** The fields a reader fills in, by the names the backend's errors use. */
type Field = 'reply_to' | 'subject' | 'body';

/** One error message per field that has one. */
type FieldErrors = Partial<Record<Field, string>>;

const FIELDS: readonly Field[] = ['reply_to', 'subject', 'body'];

/** The backend's own limits. Both sides count UTF-16 units, so they agree. */
const MAX_LENGTH: Record<Field, number> = { reply_to: 254, subject: 200, body: 5000 };

/** What the tooltip calls a field that is empty, and one that is too long. */
const MISSING_NAME: Record<Field, string> = {
  reply_to: 'a return address',
  subject: 'a subject',
  body: 'a message',
};
const PRESENT_NAME: Record<Field, string> = {
  reply_to: 'the return address',
  subject: 'the subject',
  body: 'the message',
};

/** The parts of a Problem JSON error the composer shows. */
interface Problem {
  detail?: string;
  errors?: { field: string; message: string }[];
}

/** Joins "a subject" and "a message" into "a subject and a message". */
const LIST = new Intl.ListFormat('en', { style: 'long', type: 'conjunction' });

/**
 * The console's left column: a real form that sends a message to the station.
 *
 * The page's own lede promises "type something, choose a return address,
 * press the red key", so it does that. The design mock draws a canned message
 * behind a fixed `mailto:`; that is read here as a picture of the filled-in
 * state rather than as the specification, because a page describing a
 * behaviour it does not have is worse than one that never claimed it.
 *
 * Plain signals and `(input)`, no `FormGroup` and no `[formControl]`. The form
 * is three fields with two rules — everything filled, nothing too long — which
 * a forms library would cost more to wire than it saves.
 *
 * No `maxlength` on any field: it cuts a long pasted text without a word. The
 * field keeps the whole text, says how far over it is, and the key refuses.
 *
 * The send key is `aria-disabled` rather than `disabled`, and `submit()`
 * refuses instead. A truly disabled button fires no mouse events, so it can
 * carry no tooltip, and it leaves the tab order, so a keyboard reader meets a
 * control that has silently vanished. Marked this way it stays hoverable,
 * focusable and announced — and it still cannot send, because the guard is in
 * the handler where it belongs rather than in the markup.
 *
 * The only Material component on the page, and it is here for what the native
 * `title` attribute cannot do: appear without a browser-controlled delay, in
 * the station's own typeface, and reach a keyboard reader on focus as well as
 * a pointer on hover.
 */
@Component({
  selector: 'app-transmission-composer',
  imports: [MatTooltipModule],
  styleUrls: [
    '../../../core/styles/panel.css',
    '../../../core/styles/screen.css',
    './transmission-composer.css',
  ],
  templateUrl: './transmission-composer.html',
})
export class TransmissionComposer {
  private readonly transmissions = inject(TransmissionsApiService);

  protected readonly replyTo = signal('');
  protected readonly subject = signal('');
  protected readonly body = signal('');

  private readonly values: Record<Field, WritableSignal<string>> = {
    reply_to: this.replyTo,
    subject: this.subject,
    body: this.body,
  };

  /** What the backend refused in the last attempt, until its field is edited. */
  private readonly refused = signal<FieldErrors>({});

  /** The fields over their limit, counted trimmed, because that is what is sent. */
  private readonly tooLong = computed(() =>
    FIELDS.filter((field) => this.trimmed(field).length > MAX_LENGTH[field]),
  );

  /** The line under each field. A length error wins: the reader can see it change. */
  protected readonly errors = computed<FieldErrors>(() => {
    const errors: FieldErrors = { ...this.refused() };
    for (const field of this.tooLong()) {
      errors[field] = `Too long: ${this.trimmed(field).length} of ${MAX_LENGTH[field]} characters.`;
    }
    return errors;
  });

  protected readonly state = signal<ComposerState>('idle');

  /** What went wrong, in words a reader can act on. */
  protected readonly failure = signal('');

  protected readonly sending = computed(() => this.state() === 'sending');
  protected readonly sent = computed(() => this.state() === 'sent');

  /**
   * Every field filled and within its limit, and nothing already in flight.
   * Whitespace does not count as filled — a subject of three spaces is an
   * empty subject.
   */
  protected readonly canSend = computed(
    () =>
      !this.sending() &&
      this.tooLong().length === 0 &&
      FIELDS.every((field) => this.trimmed(field).length > 0),
  );

  /**
   * Why the key will not fire, in words, or empty when it will.
   *
   * Shown as the button's tooltip and, through `MatTooltip`'s own
   * `aria-describedby`, as its accessible description. A control that refuses
   * without saying why leaves the reader hunting the form for the field they
   * missed, and the component already knows which one it is.
   *
   * Empty is the off switch: `MatTooltip` shows nothing for an empty message,
   * so the key that works carries no tooltip without a second flag to bind.
   */
  protected readonly blockedReason = computed(() => {
    if (this.sending()) {
      return 'Sending — wait for the station to answer.';
    }
    const missing = FIELDS.filter((field) => this.trimmed(field) === '');
    if (missing.length > 0) {
      const names = missing.map((field) => MISSING_NAME[field]);
      return `Needs ${LIST.format(names)} before it can transmit.`;
    }
    const tooLong = this.tooLong();
    if (tooLong.length > 0) {
      const names = tooLong.map((field) => PRESENT_NAME[field]);
      return `Shorten ${LIST.format(names)} before it can transmit.`;
    }
    return '';
  });

  /**
   * Stores what was typed. The backend's error was about the old text, so it
   * goes, and the general line goes with the last of them.
   */
  protected edit(field: Field, value: string): void {
    this.values[field].set(value);
    if (this.refused()[field] === undefined) {
      return;
    }
    this.refused.update((errors) => ({ ...errors, [field]: undefined }));
    if (FIELDS.every((name) => this.refused()[name] === undefined)) {
      this.failure.set('');
    }
  }

  protected submit(event: Event): void {
    // A plain <form> rather than a forms-module directive, so the browser's
    // own navigation has to be stopped by hand.
    event.preventDefault();
    if (!this.canSend()) {
      return;
    }

    this.state.set('sending');
    this.failure.set('');
    this.refused.set({});

    this.transmissions
      .send({
        reply_to: this.trimmed('reply_to'),
        subject: this.trimmed('subject'),
        body: this.trimmed('body'),
        copy_to_sender: false,
      })
      .subscribe({
        next: () => this.state.set('sent'),
        error: (error: HttpErrorResponse) => {
          const refused = this.fieldErrors(error);
          this.state.set('failed');
          this.refused.set(refused);
          this.failure.set(
            Object.keys(refused).length > 0 ? 'Some fields need a change.' : this.describe(error),
          );
        },
      });
  }

  /**
   * The backend's errors by field. An error on a field the form does not show
   * is left out, so the general line reports it instead.
   */
  private fieldErrors(error: HttpErrorResponse): FieldErrors {
    const refused: FieldErrors = {};
    for (const { field, message } of (error.error as Problem | null)?.errors ?? []) {
      const known = FIELDS.find((name) => name === field);
      if (known) {
        // One field can break two rules at once.
        refused[known] = refused[known] ? `${refused[known]}; ${message}` : message;
      }
    }
    return refused;
  }

  private trimmed(field: Field): string {
    return this.values[field]().trim();
  }

  /**
   * A readable line for a failure.
   *
   * Prefers the server's own Problem JSON `detail`, which is the only text
   * that can explain a rejection this component knows nothing about — a rate
   * limit, a blocked sender — and falls back to the status when there is none. A
   * `429` is shown like any other failure: the rate limit is the backend's
   * business, and the reader only needs to know the message did not go.
   */
  private describe(error: HttpErrorResponse): string {
    const detail = (error.error as Problem | null)?.detail;
    if (detail) {
      return detail;
    }
    return error.status === 0
      ? 'No carrier — the station could not be reached.'
      : `The station refused the transmission (${error.status}).`;
  }

  protected retry(): void {
    this.state.set('idle');
    this.failure.set('');
  }
}
