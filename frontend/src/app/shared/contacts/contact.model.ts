/**
 * One way to reach the station's owner, exactly as the backend serves it.
 *
 * Deliberately free of view decisions — no icon, no new-tab flag, no styling
 * hook. Those differ per consumer (the hero's card, the Contact page), so each
 * derives its own; the wire format stays the same for both.
 */
export interface Contact {
  /** Stable key (`mail`, `github`, `linkedin`) — what a template tracks by. */
  id: string;
  /** Short channel name shown beside the link ("MAIL"). */
  channel: string;
  /** The address as a reader should see it. */
  label: string;
  /** Where it points, protocol included (`mailto:…`, `https://…`). */
  href: string;
}
