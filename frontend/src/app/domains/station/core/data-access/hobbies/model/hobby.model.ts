import { HOBBY_SKIES, HobbySkyId } from '@station/core/components/hobbies-sky/hobbies-sky-catalog';
import { HobbyDto } from './hobby.dto';

/**
 * One hobby as the app uses it: a {@link HobbyDto} whose `id` has been checked
 * against the sky catalog.
 *
 * Spelled as a narrowing of the wire type rather than a second field list, so
 * a field added to the contract appears here without being typed twice. The
 * narrow type can only be earned at the boundary — a response is an unchecked
 * cast, so a served `"id": "nope"` would satisfy it and then draw nothing —
 * which is what {@link isChartableHobby} is for.
 *
 * `number` is the chart's catalogue number ("01"). The wire does not carry it.
 * {@link HobbiesApiService} generates it from the hobby's position in the
 * list, not from `sort_order`, which may have gaps and ties. A string, because
 * the leading zero is part of the name, not formatting. The number is not
 * stable: inserting or deleting a hobby renumbers every hobby after it.
 */
export type Hobby = ChartableHobbyDto & { number: string };

/** A served hobby whose `id` names a sky in the catalog, not yet numbered. */
export type ChartableHobbyDto = Omit<HobbyDto, 'id'> & { id: HobbySkyId };

/** The hobbies, with the envelope and the unknown skies gone. */
export interface HobbiesResponse {
  hobbies: Hobby[];
}

/**
 * Whether a served hobby names a sky the catalog can actually draw.
 *
 * Dropped at the boundary rather than skipped by each consumer, so the head's
 * `CHARTED` and `BRIGHTEST`, the strip's count and the charts themselves are
 * all derived from one list and cannot disagree about which hobbies exist.
 */
export function isChartableHobby(dto: HobbyDto): dto is ChartableHobbyDto {
  return Object.hasOwn(HOBBY_SKIES, dto.id);
}
