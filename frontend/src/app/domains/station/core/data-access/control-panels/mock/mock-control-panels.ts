import { ControlPanelsResponse } from '../model/control-panel.model';

/** Weeks of history the grid shows — three months. It is seven rows tall. */
const HEATMAP_WEEKS = 13;

/**
 * The design's own heat pattern, reproduced rather than re-invented.
 *
 * The mock exists so a ported instrument can be held against the design side
 * by side; a second random fill would make every cell a false difference. So
 * this is the design's seeded LCG verbatim — seed 11, `s * 16807 % 2147483647`
 * — with the same square (which skews the grid toward quiet days) and the same
 * 0.1 floor for the quietest cells.
 */
function designHeatmap(): number[] {
  let seed = 11;

  const next = (): number => {
    seed = (seed * 16807) % 2147483647;
    return seed / 2147483647;
  };

  return Array.from({ length: HEATMAP_WEEKS * 7 }, () => {
    const v = next() ** 2;
    return Number((v < 0.16 ? 0.1 : Math.min(0.14 + v * 1.05, 1)).toFixed(2));
  });
}

/**
 * Stand-in payload for `/control-panels` until a backend serves the route.
 *
 * Every value is the design's, so an instrument built against this mock can be
 * compared to `Home.html` directly and any difference is the port's, not the
 * data's.
 */
export const MOCK_CONTROL_PANELS: ControlPanelsResponse = {
  availability: { level: 'BUSY', percent: 80 },
  station_state: {
    project: 'personal-site',
    branch: 'main',
    commits_this_week: 12,
    tests_passing: 384,
    tests_total: 384,
    status: 'running',
  },
  commit_activity: {
    total: 1284,
    heatmap: designHeatmap(),
  },
  stack: {
    channels: [
      { label: 'Java', level: 100 },
      { label: 'Spring', level: 80 },
      { label: 'Angular', level: 60 },
      { label: 'Database', level: 70 },
      { label: 'Message broker', level: 80 },
      { label: 'K8S', level: 60 },
      { label: 'Tech Design', level: 80 },
    ],
  },
};
