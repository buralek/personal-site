/**
 * One way to reach the station's owner, exactly as the backend serves it.
 *
 * Deliberately free of view decisions — no icon, no new-tab flag, no styling
 * hook. Those differ per consumer (the home page's card, the Contact page), so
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
