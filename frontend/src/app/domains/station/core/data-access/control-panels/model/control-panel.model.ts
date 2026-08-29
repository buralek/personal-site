/**
 * The four instrument readings behind the Station Control Panel.
 *
 * Field names are `snake_case` because that is what the wire carries, and the
 * model mirrors the payload field-for-field rather than re-casing it — a model
 * that renames fields becomes a second, undocumented spelling of the response.
 * Component inputs, signals and locals stay camelCase, as ordinary TypeScript;
 * the two conventions meet at the property access and neither is bent to match
 * the other.
 *
 * One interface per instrument, named for it. Each instrument component takes
 * its own type by name, so its contract is readable at its own file and one
 * instrument's fields can change without every other input type being
 * restated.
 */

/**
 * The three zones the availability gauge is divided into, `UPPER_SNAKE_CASE`
 * as the wire spells them.
 *
 * A union of string literals rather than a TypeScript `enum`, because an
 * `enum` is a runtime object and this is a compile-time fact. The response is
 * cast, never parsed, so an `enum` would validate nothing at the boundary
 * while giving each value a second spelling (`AvailabilityLevel.Busy` for
 * `'BUSY'`) — the same drift this file avoids by not re-casing fields. A union
 * also compares directly in a template, where an `enum` has to be re-exported
 * as a component field before a template can name it.
 */
export type AvailabilityLevel = 'OPEN' | 'SOON' | 'BUSY';

/** How open the station is to new work — the gauge's reading. */
export interface AvailabilityPanel {
  /** Which zone the needle sits in, and what colour the reading takes. */
  level: AvailabilityLevel;
  /** 0–100, the needle's angle along the arc. */
  percent: number;
}

/** What the CRT readout shows: the project the station is working on now. */
export interface StationStatePanel {
  /** Repository as it should be read, tag included (`warehouse-fleet/v2`). */
  project: string;
  branch: string;
  commits_this_week: number;
  tests_passing: number;
  tests_total: number;
  /** Free text shown beside the blinking cursor (`deploying`). */
  status: string;
}

/** The contribution heat grid and the totals printed around it. */
export interface CommitActivityPanel {
  /** The window the totals cover, as the instrument's label states it. */
  weeks: number;
  /** Commits across that whole window. */
  total: number;
  streak_days: number;
  /**
   * One intensity per cell, in fill order. Its length is what decides how many
   * cells the grid draws — the grid is seven rows tall, so the column count
   * follows from the array rather than from `weeks`.
   */
  heatmap: number[];
}

/** Self-rated proficiency per technology — the equalizer's bars. */
export interface StackPanel {
  channels: { label: string; level: number }[];
}

/**
 * The payload `GET /control-panels` answers with.
 *
 * The station has exactly one control panel, and a singleton is served as its
 * own representation at the top level: these four fields, no wrapper. An
 * `items` array of one would buy room to reach N panels, which is not coming,
 * and would charge every read an `items[0]` typed `undefined` where the
 * contract says it cannot be. The top level is still an object, so a fifth
 * instrument can be added without breaking any client.
 */
export interface ControlPanelsResponse {
  availability: AvailabilityPanel;
  station_state: StationStatePanel;
  commit_activity: CommitActivityPanel;
  stack: StackPanel;
}
