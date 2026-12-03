-- The station's contact channels, served by GET /contacts.
--
-- Columns are named after the JSON properties they become: the snake_case
-- naming strategy and Hibernate's physical naming meet here, so no entity
-- field needs a @Column name.
--
-- The seed is content, not test data. Changing it means a new migration;
-- this file never changes once applied.
create table contacts (
    -- Stable key the FE tracks rows by ("github", "linkedin").
    id            text    primary key,
    -- The FE draws channels in payload order. A table has none of its own.
    sort_order    integer not null unique,
    channel       text    not null,
    label         text    not null,
    -- Empty, never null, for a channel with no address: the FE contract types
    -- href as a plain string.
    href          text    not null,
    hint          text    not null,
    state         text    not null check (state in ('LIVE', 'OFF')),
    -- Whether the Home card shows this channel. The Contacts console shows all.
    high_priority boolean not null
);

-- Public values only: this file is committed. E-mail carries no address,
-- because a visitor writes through the site's form instead.
insert into contacts (id, sort_order, channel, label, href, hint, state, high_priority) values
    ('email',    1, 'E-MAIL',   'through the form on this page',  '',                                  'usually within 3 days', 'LIVE', false),
    ('github',   2, 'GITHUB',   'github.com/test-user',           'https://github.com/buralek',      'for code & issues',     'LIVE', true),
    ('linkedin', 3, 'LINKEDIN', '/in/test-user',                  'https://www.linkedin.com/in/aleksandr-burashnikov-524569172/', 'recruiters welcome',    'LIVE', true),
    ('post',     4, 'POST',     'Haarlem Station',  '',                                  'the slow lane',         'OFF',  false);
