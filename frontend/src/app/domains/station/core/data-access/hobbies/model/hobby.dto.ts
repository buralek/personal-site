/**
 * One hobby's star chart **exactly as the wire carries it**, and nothing more.
 *
 * This file is the contract and deliberately imports nothing of this app's
 * own: a type here changes when the backend changes, never because a frontend
 * catalog was renamed. That is why `id` is a plain `string` — the server
 * promises a string, and narrowing it to the sky catalog's ids would make the
 * contract depend on our artwork while guaranteeing nothing about what
 * actually arrives over HTTP.
 *
 * Nothing outside {@link HobbiesApiService} should use this type. The service
 * validates a response into {@link Hobby}, which is what the rest of the app is
 * written against.
 *
 * Property names are `snake_case` because the JSON is.
 */
export interface HobbyDto {
  /** Stable key, and which sky the chart is drawn with, by catalog id. */
  id: string;
  /**
   * The chart's catalogue number ("01").
   *
   * A string because the leading zero is part of the name, not formatting.
   */
  number: string;
  /** The hobby's name ("BOARD GAMES"). */
  name: string;
  /** The sub-name under it ("NOUGHTS & CROSSES"). */
  full_name: string;
  /** The constellation's figure and its one-line story. */
  myth: string;
  /** Where the chart sits on the sky, as printed ("03h 47m"). */
  right_ascension: string;
  /**
   * Apparent magnitude: lower is brighter. A number, because the page picks
   * the brightest hobby as a minimum over it.
   */
  magnitude: number;
}

/**
 * The payload `GET /hobbies` answers with.
 *
 * An object wrapping the list, never a bare array, so the collection can grow
 * a cursor or a total later without breaking its clients. It stops at
 * {@link HobbiesApiService}, which unwraps it.
 */
export interface HobbiesResponseDto {
  hobbies: HobbyDto[];
}
