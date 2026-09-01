/**
 * One way to reach the station's owner, exactly as the backend serves it.
 *
 * Deliberately free of view decisions — no icon, no new-tab flag, no styling
 * hook. Those differ per consumer (the home page's card, the Contacts page), so
 * each derives its own; the wire format stays the same for both.
 */
export interface Contact {
  /** Stable key (`github`, `linkedin`) — what a template tracks by. */
  id: string;
  /** Short channel name shown beside the link ("GITHUB"). */
  channel: string;
  /** The address as a reader should see it. */
  label: string;
  /** Where it points, protocol included (`https://…`). */
  href: string;
}

/**
 * The payload `GET /contacts` answers with.
 *
 * An object wrapping the list, never a bare array: an envelope is what lets
 * the collection grow a cursor or a total later without breaking its clients.
 * It stops at {@link ContactsApiService}, which unwraps it — nothing
 * downstream of the service knows it exists.
 */
export interface ContactsResponse {
  items: Contact[];
}
