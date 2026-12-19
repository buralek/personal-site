import boardGamesSky from './assets/board-games-sky.svg';
import cyclingSky from './assets/cycling-sky.svg';
import dungeonsAndDragonsSky from './assets/dungeons-and-dragons-sky.svg';
import emptySky from './assets/empty-sky.svg';
import footballSky from './assets/football-sky.svg';
import pingPongSky from './assets/ping-pong-sky.svg';
import plantsSky from './assets/plants-sky.svg';
import readingSky from './assets/reading-sky.svg';
import videoGamesSky from './assets/video-games-sky.svg';
import warhammer40kSky from './assets/warhammer-40k-sky.svg';

export type HobbySkyId =
  | 'board-games'
  | 'cycling'
  | 'football'
  | 'video-games'
  | 'dungeons-and-dragons'
  | 'reading'
  | 'warhammer-40k'
  | 'ping-pong'
  | 'plants';

/**
 * A patch of night sky: the gradient and the background stars, plus a
 * constellation when the sky belongs to a hobby.
 *
 * Nothing printed over the sky belongs here — a chart's number and its corner
 * brackets are the chart's own markup — so the artwork can be redrawn without
 * touching the data that labels it.
 */
export interface SkyArt {
  /** What the sky shows, read aloud as the image's `alt`. */
  name: string;
  sprite: string;
  /** The drawing's natural size, taken from its asset's `viewBox`. */
  width: number;
  height: number;
}

/** A hobby's own sky, with its constellation. */
export interface HobbySkyArt extends SkyArt {
  id: HobbySkyId;
}

/**
 * Keyed rather than ordered: this is the set of skies that exist, not a draw
 * list. The order charts appear in comes from whoever serves the hobbies.
 *
 * Every sky is 400×280 today, but the size is stated per entry: it is a fact
 * about each file, and a sky redrawn at another size should change one entry.
 */
export const HOBBY_SKIES: Readonly<Record<HobbySkyId, HobbySkyArt>> = {
  'board-games': {
    id: 'board-games',
    name: 'The Hash, the board games constellation',
    sprite: boardGamesSky,
    width: 400,
    height: 280,
  },
  cycling: {
    id: 'cycling',
    name: 'The Two Wheels, the cycling constellation',
    sprite: cyclingSky,
    width: 400,
    height: 280,
  },
  football: {
    id: 'football',
    name: 'The Ball, the football constellation',
    sprite: footballSky,
    width: 400,
    height: 280,
  },
  'video-games': {
    id: 'video-games',
    name: 'The Controller, the video games constellation',
    sprite: videoGamesSky,
    width: 400,
    height: 280,
  },
  'dungeons-and-dragons': {
    id: 'dungeons-and-dragons',
    name: 'The Icosahedron, the Dungeons & Dragons constellation',
    sprite: dungeonsAndDragonsSky,
    width: 400,
    height: 280,
  },
  reading: {
    id: 'reading',
    name: 'The Reader, the reading constellation',
    sprite: readingSky,
    width: 400,
    height: 280,
  },
  'warhammer-40k': {
    id: 'warhammer-40k',
    name: 'The Horned Skull, the Warhammer 40K constellation',
    sprite: warhammer40kSky,
    width: 400,
    height: 280,
  },
  'ping-pong': {
    id: 'ping-pong',
    name: 'The Paddle, the ping pong constellation',
    sprite: pingPongSky,
    width: 400,
    height: 280,
  },
  plants: {
    id: 'plants',
    name: 'The Fern, the plants constellation',
    sprite: plantsSky,
    width: 400,
    height: 280,
  },
};

/**
 * The sky drawn for a hobby the catalog has no artwork for: the night gradient
 * and the background stars, with no constellation.
 *
 * Kept outside {@link HOBBY_SKIES}, because it belongs to no hobby. The owner
 * may add a hobby before its artwork exists; the hobby still shows, over this
 * sky. Same 400×280 size as every hobby's sky, so the chart keeps its shape.
 *
 * The `alt` names no hobby: the chart's caption already does.
 */
export const EMPTY_SKY: SkyArt = {
  name: 'An uncharted patch of sky',
  sprite: emptySky,
  width: 400,
  height: 280,
};

/**
 * The sky to draw for a hobby id: its own, or {@link EMPTY_SKY} when the
 * catalog has none.
 *
 * Takes a plain `string`, because ids come from the backend, which does not
 * know this catalog.
 */
export function skyFor(id: string): SkyArt {
  return Object.hasOwn(HOBBY_SKIES, id) ? HOBBY_SKIES[id as HobbySkyId] : EMPTY_SKY;
}
