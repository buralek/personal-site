import { ProjectState } from '@station/core/data-access/projects/model/project.model';

/** How a state is drawn and printed. */
export interface StateKey {
  /** The CSS class that carries the state's colour. */
  cssClass: string;
  /** What a reader sees. The wire's underscore never reaches the page. */
  label: string;
}

/**
 * Every state, in the order the legend prints them.
 *
 * The legend, the map's tags and the dossier cards all read this one map, so
 * a dot and the key that explains it cannot diverge.
 */
export const STATE_KEYS: Record<ProjectState, StateKey> = {
  LIVE: { cssClass: 'live', label: 'LIVE' },
  SHIPPING: { cssClass: 'ship', label: 'SHIPPING' },
  ON_RECONSTRUCTION: { cssClass: 'rec', label: 'ON RECONSTRUCTION' },
};
