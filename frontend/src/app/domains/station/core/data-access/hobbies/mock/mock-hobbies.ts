import { HobbiesResponse } from '../model/hobby.model';

/**
 * Stand-in payload for `/hobbies` until a backend serves the route.
 *
 * Typed as the validated {@link HobbiesResponse} rather than the wire DTO, so a
 * mistyped `id` fails the build here instead of quietly costing a chart. A
 * `Hobby` is a `HobbyDto`, so this is still a valid body for the interceptor.
 *
 * Ordered by `number`, which is the order the atlas draws them in.
 */
export const MOCK_HOBBIES: HobbiesResponse = {
  hobbies: [
    {
      id: 'board-games',
      number: '01',
      name: 'BOARD GAMES',
      full_name: 'NOUGHTS & CROSSES',
      myth: 'The Hash — four stars on the crossings, one at the centre.',
      right_ascension: '03h 47m',
      magnitude: 2.4,
    },
    {
      id: 'cycling',
      number: '02',
      name: 'CYCLING',
      full_name: 'URBAN',
      myth: 'The Two Wheels — always rolling east.',
      right_ascension: '05h 12m',
      magnitude: 1.8,
    },
    {
      id: 'football',
      number: '03',
      name: 'FOOTBALL',
      full_name: 'FIVE-A-SIDE',
      myth: 'The Ball — five faces round one centre, never still.',
      right_ascension: '08h 22m',
      magnitude: 2.9,
    },
    {
      id: 'video-games',
      number: '04',
      name: 'VIDEO GAMES',
      full_name: 'THE PAD',
      myth: 'The Controller — a cross and four buttons.',
      right_ascension: '06h 58m',
      magnitude: 3.1,
    },
    {
      id: 'dungeons-and-dragons',
      number: '05',
      name: 'DUNGEONS & DRAGONS',
      full_name: 'D20',
      myth: 'The Icosahedron — twenty faces, one of them decides.',
      right_ascension: '11h 05m',
      magnitude: 1.5,
    },
    {
      id: 'reading',
      number: '06',
      name: 'READING',
      full_name: 'THE BOOK',
      myth: 'The Reader — a book left open, glasses resting.',
      right_ascension: '13h 41m',
      magnitude: 3.4,
    },
    {
      id: 'warhammer-40k',
      number: '07',
      name: 'WARHAMMER 40K',
      full_name: 'TABLETOP WARGAMING',
      myth: 'The Horned Skull — painted long before it fights.',
      right_ascension: '09h 33m',
      magnitude: 2.7,
    },
    {
      id: 'ping-pong',
      number: '08',
      name: 'PING PONG',
      full_name: 'THE PADDLE',
      myth: 'The Paddle — one red moon, struck, and a small white star leaving it.',
      right_ascension: '06h 12m',
      magnitude: 3.1,
    },
    {
      id: 'plants',
      number: '09',
      name: 'PLANTS',
      full_name: 'THE FERN',
      myth: 'The Fern — thirteen fronds thrown from one pot, watered on Sundays.',
      right_ascension: '04h 26m',
      magnitude: 2.2,
    },
  ],
};
