/**
 * A message the console sends to the station, exactly as it goes on the wire.
 *
 * `snake_case` because the JSON is, per the Zalando guidelines this repo
 * follows. What the composer holds in signals stays camelCase; only the
 * payload is spelled this way.
 *
 * **No destination field, deliberately.** The server holds the single address
 * it delivers to. A payload that named its own recipient would make this
 * endpoint a relay anyone could aim at a third party, and no amount of
 * validation downstream fixes a contract that accepts the target as input.
 */
export interface TransmissionRequest {
  /** Where the station should answer. The sender's address, not its own. */
  reply_to: string;
  subject: string;
  body: string;
  /** The contract requires it, but the station sends no copy: always `false`. */
  copy_to_sender: boolean;
}
