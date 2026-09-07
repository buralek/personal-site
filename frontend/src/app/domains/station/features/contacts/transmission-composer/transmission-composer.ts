import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { MatTooltipModule } from '@angular/material/tooltip';

import { TransmissionsApiService } from '@station/core/data-access/transmissions/transmissions-api.service';

/** Where the form is in its one-shot lifecycle. */
type ComposerState = 'idle' | 'sending' | 'sent' | 'failed';

/** Joins "a subject" and "a message" into "a subject and a message". */
const LIST = new Intl.ListFormat('en', { style: 'long', type: 'conjunction' });

/**
 * The console's left column: a real form that sends a message to the station.
 *
 * The page's own lede promises "type something, choose a return frequency,
 * press the red key", so it does that. The design mock draws a canned message
 * behind a fixed `mailto:`; that is read here as a picture of the filled-in
 * state rather than as the specification, because a page describing a
 * behaviour it does not have is worse than one that never claimed it.
 *
 * Plain signals and `(input)`, no `FormGroup` and no `[formControl]`. The form
 * is four fields with one cross-field rule — everything filled — which a
 * forms library would cost more to wire than it saves.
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
    '../../../shared/styles/panel.css',
    '../../../shared/styles/screen.css',
    './transmission-composer.css',
  ],
  templateUrl: './transmission-composer.html',
})
export class TransmissionComposer {
  private readonly transmissions = inject(TransmissionsApiService);

  protected readonly replyTo = signal('');
  protected readonly subject = signal('');
  protected readonly body = signal('');
  protected readonly copyToSender = signal(true);

  protected readonly state = signal<ComposerState>('idle');

  /** What went wrong, in words a reader can act on. */
  protected readonly failure = signal('');

  protected readonly sending = computed(() => this.state() === 'sending');
  protected readonly sent = computed(() => this.state() === 'sent');

  /**
   * Every field filled, and nothing already in flight. Whitespace does not
   * count as filled — a subject of three spaces is an empty subject.
   */
  protected readonly canSend = computed(
    () =>
      !this.sending() &&
      this.replyTo().trim().length > 0 &&
      this.subject().trim().length > 0 &&
      this.body().trim().length > 0,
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
    const missing = [
      this.replyTo().trim() ? '' : 'a return address',
      this.subject().trim() ? '' : 'a subject',
      this.body().trim() ? '' : 'a message',
    ].filter((part) => part !== '');

    return missing.length > 0 ? `Needs ${LIST.format(missing)} before it can transmit.` : '';
  });

  protected submit(event: Event): void {
    // A plain <form> rather than a forms-module directive, so the browser's
    // own navigation has to be stopped by hand.
    event.preventDefault();
    if (!this.canSend()) {
      return;
    }

    this.state.set('sending');
    this.failure.set('');

    this.transmissions
      .send({
        reply_to: this.replyTo().trim(),
        subject: this.subject().trim(),
        body: this.body().trim(),
        copy_to_sender: this.copyToSender(),
      })
      .subscribe({
        next: () => this.state.set('sent'),
        error: (error: HttpErrorResponse) => {
          this.state.set('failed');
          this.failure.set(this.describe(error));
        },
      });
  }

  /**
   * A readable line for a failure.
   *
   * Prefers the server's own Problem JSON `detail`, which is the only text
   * that can explain a rejection this component knows nothing about — a length
   * cap, a rate limit — and falls back to the status when there is none. A
   * `429` is shown like any other failure: the rate limit is the backend's
   * business, and the reader only needs to know the message did not go.
   */
  private describe(error: HttpErrorResponse): string {
    const detail = (error.error as { detail?: string } | null)?.detail;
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
