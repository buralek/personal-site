/**
 * How much of a facility exists on this website.
 *
 * - `LIVE`: it exists here and is complete.
 * - `SHIPPING`: it exists here, but some features are not ready.
 * - `ON_RECONSTRUCTION`: it does not exist here.
 *
 * Three values, and three is the whole vocabulary: the map prints a legend of
 * every one of them, so a state the legend cannot explain must not exist.
 *
 * `UPPER_SNAKE_CASE` because enum values on the wire are, per the Zalando
 * guidelines this repo follows.
 */
export type ProjectState = 'LIVE' | 'SHIPPING' | 'ON_RECONSTRUCTION';

/**
 * One facility's dossier **exactly as the wire carries it**, and nothing more.
 *
 * This file is the contract and deliberately imports nothing of this app's
 * own: a type here changes when the backend changes, never because a frontend
 * catalog was renamed. That is why `building_id` is a plain `string` — the
 * server promises a string, and narrowing it to a type the catalog defines
 * would make the contract depend on our artwork, while guaranteeing nothing
 * about what actually arrives over HTTP.
 *
 * Nothing outside {@link ProjectsApiService} should use this type. The service
 * validates a response into {@link Project}, which is what the rest of the app
 * is written against.
 *
 * Property names are `snake_case` because the JSON is. That stops at the
 * payload: signals, locals and component inputs reading these values stay
 * camelCase, as ordinary TypeScript.
 */
export interface ProjectDto {
  /**
   * Stable key and the one path segment its page is reached at: the frontend
   * composes `/projects/<url>` from it.
   *
   * Required, not optional. A facility without one would be a structure a
   * reader can select and never enter — and the route it builds always
   * resolves, to the project's own page once it has one and to the
   * under-reconstruction page until then.
   */
  url: string;
  /**
   * Where the facility sits in the list. The response already arrives sorted
   * by it, so no consumer sorts.
   *
   * Two facilities may share a value; the backend breaks the tie by `url`.
   * The FE never prints it: the dossier number comes from the position.
   */
  sort_order: number;
  /** Which structure the facility is drawn as, by catalog id. */
  building_id: string;
  /** What kind of structure it is ("GEODESIC GLASS DOME · TYPE-H"). */
  facility_type: string;
  /** The map tag's own short name ("PERSONAL SITE STATION"). */
  short_label: string;
  /** The facility's full name ("Haarlem Station · Personal Site"). */
  name: string;
  state: ProjectState;
  /**
   * Where the facility lives when it lives outside this website, or `null`.
   * `null` means the way in leads to its page here, `/projects/<url>`.
   */
  site_url: string | null;
  summary: string;
  /** First year of work. An integer: `2017 → 2022` is a rendering, not data. */
  year_from: number;
  /** Last year of work, or `null` while the facility is still running. */
  year_to: number | null;
  /** The company it was built at ("Netcracker", "Picnic"). */
  company: string;
  /** The company's website, or `null` when it has none to link to. */
  company_url: string | null;
  /** The role held there ("Senior Java Engineer"). */
  position: string;
  stack: string[];
}

/**
 * The payload `GET /projects` answers with.
 *
 * The list arrives in display order: by `sort_order`, then by `url`.
 *
 * An object wrapping the list, never a bare array: an envelope is what lets
 * the collection grow a cursor or a total later without breaking its clients.
 * It stops at {@link ProjectsApiService}, which unwraps it — nothing
 * downstream of the service knows it exists.
 *
 * The array is named for what it holds rather than the Zalando guidelines'
 * generic `items`; the deviation and its reason are recorded in this repo's
 * API rule, which is where any departure from those guidelines has to be
 * written down.
 */
export interface ProjectsResponseDto {
  projects: ProjectDto[];
}
