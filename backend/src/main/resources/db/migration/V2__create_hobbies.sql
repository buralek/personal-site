-- The hobbies the star atlas charts. GET /hobbies reads them, and the owner
-- writes them through PUT and DELETE on /hobbies/{hobby-id}.
--
-- Columns are named after the JSON properties they become: the snake_case
-- naming strategy and Hibernate's physical naming meet here, so no entity
-- field needs a @Column name.
--
-- The seed is only the initial content. After it, the owner changes hobbies
-- through the API, never through a new migration. Once merged to main, this
-- file never changes: a schema change is a new migration.
create table hobbies (
    -- Stable key, and the sky the FE draws the chart with ("reading"). The
    -- backend does not know the FE's sky catalog: the FE draws an unknown id
    -- over an empty sky.
    id              text             primary key,
    -- The FE draws charts in payload order, and numbers them by position
    -- ("01", "02"), so no number is stored. Not unique: moving one hobby is
    -- one write, and two rows may share a value.
    sort_order      integer          not null,
    name            text             not null,
    -- The sub-name under the hobby's name.
    full_name       text             not null,
    -- The constellation's figure and its one-line story.
    myth            text             not null,
    -- Where the chart sits on the sky, as printed ("03h 47m").
    right_ascension text             not null,
    -- Apparent magnitude: lower is brighter. The FE picks the brightest hobby
    -- as a minimum over it, so it is a number, not text.
    magnitude       double precision not null
);

-- Public values only: this file is committed.
insert into hobbies (id, sort_order, name, full_name, myth, right_ascension, magnitude) values
    ('board-games',          1, 'BOARD GAMES',        'Noughts & crosses', 'A big fan of boardgames. From Codenames to Terraforming Mars. Have more than 30 games at home.',                     '03h 47m', 2.4),
    ('cycling',              2, 'CYCLING',            'Bike',              'A most common hobby in the Netherlands.',                                                                            '05h 12m', 1.8),
    ('football',             3, 'FOOTBALL',           'Ball',              'I love football. Watch, play, video games, fantasy.',                                                                '08h 22m', 2.9),
    ('video-games',          4, 'VIDEO GAMES',        'Gamepad',           'I had my first computer and a video game when I was 5 years old.',                                                   '06h 58m', 3.1),
    ('dungeons-and-dragons', 5, 'DUNGEONS & DRAGONS', 'D20',               'Fantasy, imagination, storytelling, random. What can be better?',                                                    '11h 05m', 1.5),
    ('reading',              6, 'READING',            'Book',              'I don''t know of a more relaxing hobby. I read my first book at 6, and this love is still with me.',                 '13h 41m', 3.4),
    ('warhammer-40k',        7, 'WARHAMMER 40K',      'Skull',             'WAAAGH! Orks is never beaten in battle. If we win, we win. If we die, we die fightin'', so it don''t count.',        '09h 33m', 2.7),
    ('ping-pong',            8, 'PING PONG',          'Paddle',            'Never played good, but was playing in amateur league in my previous life in Nizhniy Novgorod.',                     '06h 12m', 3.1),
    ('plants',               9, 'PLANTS',             'Pot',               'Occasional hobby. My plants are alive much longer than my wife''s plants :). Now I''m the main gardener in the house', '04h 26m', 2.2);
