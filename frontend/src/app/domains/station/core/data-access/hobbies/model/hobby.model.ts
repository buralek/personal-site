import { HobbyDto } from './hobby.dto';

/**
 * One hobby as the app uses it: a {@link HobbyDto} plus its catalogue number.
 *
 * Spelled as an extension of the wire type rather than a second field list, so
 * a field added to the contract appears here without being typed twice.
 *
 * `id` stays a plain string. A hobby whose id names no sky in the catalog is
 * still a hobby: it is charted over an empty sky, not dropped.
 *
 * `number` is the chart's catalogue number ("01"). The wire does not carry it.
 * {@link HobbiesApiService} generates it from the hobby's position in the
 * list, not from `sort_order`, which may have gaps and ties. A string, because
 * the leading zero is part of the name, not formatting. The number is not
 * stable: inserting or deleting a hobby renumbers every hobby after it.
 */
export type Hobby = HobbyDto & { number: string };

/** The hobbies, with the envelope gone. */
export interface HobbiesResponse {
  hobbies: Hobby[];
}
