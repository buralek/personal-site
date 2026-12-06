/** Whether a channel is currently answering. */
export type ContactState = 'LIVE' | 'OFF';

/**
 * One way to reach the station's owner, exactly as the backend serves it.
 *
 * Deliberately free of view decisions — no icon, no new-tab flag, no styling
 * hook. Those differ per consumer (the home page's card, the Contacts page), so
 * each derives its own; the wire format stays the same for both.
 *
 * `hint`, `state` and `high_priority` are not exceptions to that: each is a
 * fact the station asserts about a channel, and each consumer decides what to
 * do with it. The console draws every channel it is served; the home page's
 * card draws only the high-priority live ones.
 *
 * Property names are `snake_case` because the JSON is, per the Zalando
 * guidelines this repo follows. That stops at the payload: signals, locals and
 * component inputs reading these values stay camelCase, as ordinary
 * TypeScript, and neither half should be renamed to match the other.
 */
export interface Contact {
  /** Stable key (`github`, `linkedin`) — what a template tracks by. */
  id: string;
  /**
   * Position in the list the station serves. The response is already sorted
   * by it, ties broken by `id`, so a consumer draws rows in payload order and
   * never sorts. Two channels may share a value.
   */
  sort_order: number;
  /** Short channel name shown beside the link ("GITHUB"). */
  channel: string;
  /** The address as a reader should see it. */
  label: string;
  /**
   * Where it points, protocol included (`https://…`, `mailto:…`). Empty when
   * the station serves no address — a shut channel, or one a visitor reaches
   * through the site's own form.
   */
  href: string;
  /** One line on what to expect from this channel ("usually within 3 days"). */
  hint: string;
  /** Whether it is answering. Only a `LIVE` channel with an `href` is a link. */
  state: ContactState;
  /**
   * Whether the home page's card carries this channel.
   *
   * What makes one endpoint serve two views: the station decides per channel
   * where it is exposed, in data rather than in a template, so moving a
   * channel on or off the landing page needs no frontend change at all.
   */
  high_priority: boolean;
}

/**
 * The payload `GET /contacts` answers with.
 *
 * An object wrapping the list, never a bare array: an envelope is what lets
 * the collection grow a cursor or a total later without breaking its clients.
 * It stops at {@link ContactsApiService}, which unwraps it — nothing
 * downstream of the service knows it exists.
 *
 * The array is named for what it holds rather than the Zalando guidelines'
 * generic `items`; the deviation and its reason are recorded in this repo's
 * API rule, which is where any departure from those guidelines has to be
 * written down.
 */
export interface ContactsResponse {
  contacts: Contact[];
}
