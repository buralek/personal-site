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
      full_name: 'Noughts & crosses',
      myth: 'A big fan of boardgames. From Codenames to Terraforming Mars. Have more than 30 games at home.',
      right_ascension: '03h 47m',
      magnitude: 2.4,
    },
    {
      id: 'cycling',
      number: '02',
      name: 'CYCLING',
      full_name: 'Bike',
      myth: 'A most common hobby in the Netherlands.',
      right_ascension: '05h 12m',
      magnitude: 1.8,
    },
    {
      id: 'football',
      number: '03',
      name: 'FOOTBALL',
      full_name: 'Ball',
      myth: 'I love football. Watch, play, video games, fantasy.',
      right_ascension: '08h 22m',
      magnitude: 2.9,
    },
    {
      id: 'video-games',
      number: '04',
      name: 'VIDEO GAMES',
      full_name: 'Gamepad',
      myth: 'I had my first computer and a video game when I was 5 years old.',
      right_ascension: '06h 58m',
      magnitude: 3.1,
    },
    {
      id: 'dungeons-and-dragons',
      number: '05',
      name: 'DUNGEONS & DRAGONS',
      full_name: 'D20',
      myth: 'Fantasy, imagination, storytelling, random. What can be better?',
      right_ascension: '11h 05m',
      magnitude: 1.5,
    },
    {
      id: 'reading',
      number: '06',
      name: 'READING',
      full_name: 'Book',
      myth: 'I don\'t know of a more relaxing hobby. I read my first book at 6, and this love is still with me.',
      right_ascension: '13h 41m',
      magnitude: 3.4,
    },
    {
      id: 'warhammer-40k',
      number: '07',
      name: 'WARHAMMER 40K',
      full_name: 'Skull',
      myth: 'WAAAGH! Orks is never beaten in battle. If we win, we win. If we die, we die fightin\', so it don\'t count.',
      right_ascension: '09h 33m',
      magnitude: 2.7,
    },
    {
      id: 'ping-pong',
      number: '08',
      name: 'PING PONG',
      full_name: 'Paddle',
      myth: 'Never played good, but was playing in amateur league in my previous life in Nizhniy Novgorod.',
      right_ascension: '06h 12m',
      magnitude: 3.1,
    },
    {
      id: 'plants',
      number: '09',
      name: 'PLANTS',
      full_name: 'Pot',
      myth: 'Occasional hobby. My plants are alive much longer than my wife\'s plants :). Now I\'m the main gardener in the house',
      right_ascension: '04h 26m',
      magnitude: 2.2,
    },
  ],
};
